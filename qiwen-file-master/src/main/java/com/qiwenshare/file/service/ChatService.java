package com.qiwenshare.file.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qiwenshare.common.util.DateUtil;
import com.qiwenshare.file.client.RAGFlowApiClient;
import com.qiwenshare.file.domain.ChatHistory;
import com.qiwenshare.file.domain.ChatSession;
import com.qiwenshare.file.domain.KbFileAssociation;
import com.qiwenshare.file.domain.KnowledgeBase;
import com.qiwenshare.file.domain.UserFile;
import com.qiwenshare.file.mapper.ChatHistoryMapper;
import com.qiwenshare.file.mapper.ChatSessionMapper;
import com.qiwenshare.file.mapper.KbFileAssociationMapper;
import com.qiwenshare.file.mapper.KnowledgeBaseMapper;
import com.qiwenshare.file.mapper.UserFileMapper;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.annotation.Resource;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ChatService extends ServiceImpl<ChatSessionMapper, ChatSession> {

    @Resource
    private ChatHistoryService chatHistoryService;

    @Resource
    private KnowledgeBaseMapper knowledgeBaseMapper;

    @Resource
    private RAGFlowApiClient ragflowApiClient;

    @Resource
    private SystemConfigService systemConfigService;

    @Resource
    private KbPermissionService kbPermissionService;

    @Resource
    private KbFileAssociationMapper kbFileAssociationMapper;

    @Resource
    private UserFileMapper userFileMapper;

    @Resource
    private UserConfigService userConfigService;

    public RAGFlowApiClient getRagflowApiClient() {
        return ragflowApiClient;
    }

    private final ExecutorService executor = Executors.newCachedThreadPool();

    public SseEmitter chat(String sessionId, String kbId, String question, String userId) {
        return chat(sessionId, kbId, question, userId, null);
    }

    public SseEmitter chat(String sessionId, String kbId, String question, String userId, Map<String, Object> inferenceParams) {
        SseEmitter emitter = new SseEmitter(120000L);
        final boolean[] emitterCompleted = {false};

        emitter.onCompletion(() -> emitterCompleted[0] = true);
        emitter.onTimeout(() -> emitterCompleted[0] = true);
        emitter.onError(e -> emitterCompleted[0] = true);

        executor.execute(() -> {
            try {
                safeSend(emitter, "start", sessionId, emitterCompleted);

                long startTime = System.currentTimeMillis();

                KnowledgeBase kb = knowledgeBaseMapper.selectById(kbId);
                if (kb == null) {
                    safeSend(emitter, "error", "知识库不存在", emitterCompleted);
                    safeComplete(emitter, emitterCompleted);
                    return;
                }

                if (!kbPermissionService.canAccessKb(kbId, userId)) {
                    safeSend(emitter, "error", "您没有权限访问该知识库", emitterCompleted);
                    safeComplete(emitter, emitterCompleted);
                    return;
                }

                boolean needCreateAssistant = false;
                boolean needFixAssistant = false;
                if (kb.getRagflowChatId() == null || kb.getRagflowChatId().isEmpty()) {
                    needCreateAssistant = true;
                } else {
                    try {
                        com.alibaba.fastjson2.JSONObject assistantInfo = ragflowApiClient.getChatAssistant(kb.getRagflowChatId());
                        if (assistantInfo == null) {
                            needCreateAssistant = true;
                            log.info("chat()检测到Assistant在RAGFlow中不存在(kbId={}, ragflowChatId={})，需要重建", kbId, kb.getRagflowChatId());
                        } else {
                            boolean hasCorrectDataset = false;
                            com.alibaba.fastjson2.JSONArray datasets = assistantInfo.getJSONArray("datasets");
                            if (datasets != null && !datasets.isEmpty() && kb.getRagflowDatasetId() != null) {
                                for (int i = 0; i < datasets.size(); i++) {
                                    com.alibaba.fastjson2.JSONObject ds = datasets.getJSONObject(i);
                                    if (ds != null && kb.getRagflowDatasetId().equals(ds.getString("id"))) {
                                        hasCorrectDataset = true;
                                        break;
                                    }
                                }
                            }
                            if (!hasCorrectDataset) {
                                needFixAssistant = true;
                                log.warn("chat()检测到Assistant缺少正确的dataset(kbId={}, ragflowChatId={})，需要修复", kbId, kb.getRagflowChatId());
                            }
                            com.alibaba.fastjson2.JSONObject promptObj = assistantInfo.getJSONObject("prompt");
                            if (promptObj != null) {
                                String promptText = promptObj.getString("prompt");
                                if (promptText == null || !promptText.contains("{knowledge}")) {
                                    needFixAssistant = true;
                                    log.warn("chat()检测到Assistant的prompt缺少{{knowledge}}占位符(kbId={})，需要修复", kbId);
                                }
                            } else {
                                needFixAssistant = true;
                            }
                        }
                    } catch (Exception e) {
                        needCreateAssistant = true;
                        log.warn("chat()验证Assistant是否存在时异常(kbId={}, ragflowChatId={})，将尝试重建: {}", kbId, kb.getRagflowChatId(), e.getMessage());
                    }
                }

                if (needFixAssistant && !needCreateAssistant) {
                    try {
                        Map<String, Object> fixUpdates = new HashMap<>();
                        fixUpdates.put("dataset_ids", Collections.singletonList(kb.getRagflowDatasetId()));
                        Map<String, Object> promptFix = new HashMap<>();
                        String fixPromptText = kb.getPromptTemplate();
                        if (fixPromptText == null || fixPromptText.isEmpty() || !fixPromptText.contains("{knowledge}")) {
                            fixPromptText = ragflowApiClient.getChineseDefaultSystemPrompt();
                        }
                        promptFix.put("prompt", fixPromptText);
                        fixUpdates.put("prompt", promptFix);
                        if (kb.getLlmModel() != null && !kb.getLlmModel().isEmpty()) {
                            Map<String, Object> llmFix = new HashMap<>();
                            llmFix.put("model_name", kb.getLlmModel());
                            llmFix.put("model_type", "chat");
                            fixUpdates.put("llm", llmFix);
                        }
                        boolean fixed = ragflowApiClient.updateChatAssistant(kb.getRagflowChatId(), fixUpdates);
                        if (fixed) {
                            log.info("chat()修复Assistant配置成功: kbId={}, chatId={}", kbId, kb.getRagflowChatId());
                        } else {
                            log.warn("chat()修复Assistant配置失败，将尝试重建: kbId={}", kbId);
                            needCreateAssistant = true;
                        }
                    } catch (Exception e) {
                        log.warn("chat()修复Assistant配置异常，将尝试重建: kbId={}, error={}", kbId, e.getMessage());
                        needCreateAssistant = true;
                    }
                }

                if (needCreateAssistant) {
                    if (kb.getRagflowDatasetId() == null || kb.getRagflowDatasetId().isEmpty()) {
                        safeSend(emitter, "error", "该知识库尚未同步到RAGFlow，请联系管理员", emitterCompleted);
                        safeComplete(emitter, emitterCompleted);
                        return;
                    }

                    try {
                        if (kb.getRagflowChatId() != null && !kb.getRagflowChatId().isEmpty()) {
                            boolean deleted = ragflowApiClient.deleteChatAssistant(kb.getRagflowChatId());
                            if (deleted) {
                                log.info("chat()删除旧Assistant成功: chatId={}", kb.getRagflowChatId());
                            }
                        }

                        String ragflowChatId = null;
                        try {
                            ragflowChatId = ragflowApiClient.createChatAssistant(
                                kb.getName(),
                                kb.getRagflowDatasetId(),
                                kb.getLlmModel(),
                                kb.getPromptTemplate()
                            );
                        } catch (RuntimeException e) {
                            // If creation failed due to model issue, retry without specifying model
                            if (e.getMessage() != null && e.getMessage().contains("doesn't exist")) {
                                log.warn("chat()创建Assistant因模型问题失败，尝试使用默认模型: kbId={}, error={}", kb.getKbId(), e.getMessage());
                                ragflowChatId = ragflowApiClient.createChatAssistant(
                                    kb.getName(),
                                    kb.getRagflowDatasetId(),
                                    null,
                                    kb.getPromptTemplate()
                                );
                            } else {
                                throw e;
                            }
                        }

                        if (ragflowChatId != null && !ragflowChatId.isEmpty()) {
                            kb.setRagflowChatId(ragflowChatId);
                            kb.setStatus("ready");
                            kb.setUpdateTime(DateUtil.getCurrentTime());
                            knowledgeBaseMapper.updateById(kb);
                            log.info("问答时自动修复Chat Assistant成功: kbId={}, chatId={}, assistantName={}", kb.getKbId(), ragflowChatId, kb.getName());
                        } else {
                            safeSend(emitter, "error", "该知识库尚未解析任何文件，请先上传并解析文件后再进行问答", emitterCompleted);
                            safeComplete(emitter, emitterCompleted);
                            return;
                        }
                    } catch (Exception e) {
                        log.warn("问答时自动修复Chat Assistant失败: kbId={}, error={}", kb.getKbId(), e.getMessage());
                        String errorMsg = e.getMessage();
                        if (errorMsg != null && (errorMsg.contains("doesn't own parsed file") || errorMsg.contains("没有已解析的文件"))) {
                            safeSend(emitter, "error", "该知识库尚未解析任何文件，请先上传并解析文件后再进行问答", emitterCompleted);
                        } else {
                            safeSend(emitter, "error", "知识库Chat Assistant创建失败: " + errorMsg, emitterCompleted);
                        }
                        safeComplete(emitter, emitterCompleted);
                        return;
                    }
                }

                ChatSession session = baseMapper.selectById(sessionId);
                String ragflowSessionId = null;
                if (session != null) {
                    ragflowSessionId = session.getRagflowSessionId();
                }

                if (ragflowSessionId == null || ragflowSessionId.isEmpty()) {
                    try {
                        ragflowSessionId = ragflowApiClient.createRagflowSession(kb.getRagflowChatId());
                        if (session != null) {
                            session.setRagflowSessionId(ragflowSessionId);
                            baseMapper.updateById(session);
                        }
                        log.info("为会话创建RAGFlow Session: sessionId={}, ragflowSessionId={}", sessionId, ragflowSessionId);
                    } catch (Exception e) {
                        log.error("创建RAGFlow Session失败: sessionId={}", sessionId, e);
                        safeSend(emitter, "error", "创建对话会话失败: " + e.getMessage(), emitterCompleted);
                        safeComplete(emitter, emitterCompleted);
                        return;
                    }
                }

                String model = kb.getLlmModel() != null ? kb.getLlmModel() :
                    systemConfigService.getConfigValue("ragflow", "default_llm_model");

                StringBuilder answerBuilder = new StringBuilder();
                StringBuilder sourcesBuilder = new StringBuilder();
                String finalRagflowSessionId = ragflowSessionId;

                Map<String, Object> effectiveInferenceParams = new HashMap<>();

                try {
                    Long userIdLong = null;
                    try {
                        userIdLong = Long.parseLong(userId);
                    } catch (NumberFormatException e) {
                        // ignore
                    }
                    Map<String, Object> mergedParams = userConfigService.getMergedChatParams(kbId, userIdLong);
                    if (mergedParams != null && !mergedParams.isEmpty()) {
                        effectiveInferenceParams.putAll(mergedParams);
                    }
                } catch (Exception e) {
                    log.warn("加载合并参数失败，使用默认值: {}", e.getMessage());
                }

                if (inferenceParams != null && !inferenceParams.isEmpty()) {
                    effectiveInferenceParams.putAll(inferenceParams);
                }

                ragflowApiClient.chatCompletionsStream(
                    kb.getRagflowChatId(), question, finalRagflowSessionId,
                    effectiveInferenceParams,
                    incrementalAnswer -> {
                        if (emitterCompleted[0]) return;
                        try {
                            answerBuilder.append(incrementalAnswer);
                            emitter.send(SseEmitter.event().name("chunk").data(incrementalAnswer));
                        } catch (Exception e) {
                            log.warn("发送SSE chunk失败: {}", e.getMessage());
                        }
                    },
                    sources -> sourcesBuilder.append(sources),
                    error -> {
                        if (emitterCompleted[0]) return;
                        if (error != null && (error.contains("don't own") || error.contains("doesn't exist"))) {
                            log.warn("chat()检测到Assistant不可用(kbId={}, chatId={}, error={})，清除ragflowChatId", kbId, kb.getRagflowChatId(), error);
                            kb.setRagflowChatId(null);
                            knowledgeBaseMapper.updateById(kb);
                            safeSend(emitter, "error", "知识库Assistant配置异常，请重新发起对话以自动修复", emitterCompleted);
                        } else {
                            safeSend(emitter, "error", error, emitterCompleted);
                        }
                        safeComplete(emitter, emitterCompleted);
                    },
                    () -> {
                        if (emitterCompleted[0]) return;
                        try {
                            long endTime = System.currentTimeMillis();
                            String answer = answerBuilder.toString();

                            ChatHistory chatHistory = new ChatHistory();
                            chatHistory.setSessionId(sessionId);
                            chatHistory.setUserId(userId);
                            chatHistory.setKbId(kbId);
                            chatHistory.setQuestion(question);
                            chatHistory.setAnswer(answer);
                            chatHistory.setModelUsed(model);
                            chatHistory.setResponseTime(BigDecimal.valueOf((endTime - startTime) / 1000.0));
                            chatHistory.setCreateTime(DateUtil.getCurrentTime());

                            if (sourcesBuilder.length() > 0) {
                                try {
                                    JSONObject reference = JSON.parseObject(sourcesBuilder.toString());
                                    if (reference.containsKey("chunks")) {
                                        JSONArray chunks = reference.getJSONArray("chunks");
                                        JSONArray mappedSources = new JSONArray();
                                        for (int i = 0; i < chunks.size(); i++) {
                                            JSONObject chunk = chunks.getJSONObject(i);
                                            JSONObject mappedSource = new JSONObject();
                                            String ragflowDocId = chunk.getString("document_id");
                                            String docKeyword = chunk.getString("document_keyword");
                                            mappedSource.put("fileName", docKeyword);
                                            mappedSource.put("relevance", chunk.getDouble("similarity"));
                                            mappedSource.put("content", chunk.getString("content"));
                                            mappedSource.put("documentId", ragflowDocId);
                                            mappedSource.put("filePath", "");
                                            mappedSource.put("extendName", "");
                                            mappedSource.put("userFileId", "");
                                            mappedSource.put("fileId", "");
                                            mappedSource.put("previewable", false);
                                            if (ragflowDocId != null && !ragflowDocId.isEmpty()) {
                                                try {
                                                    KbFileAssociation association = kbFileAssociationMapper.selectByRagflowDocumentId(ragflowDocId);
                                                    if (association != null && association.getUserFileId() != null) {
                                                        UserFile userFile = userFileMapper.selectById(association.getUserFileId());
                                                        if (userFile != null) {
                                                            mappedSource.put("fileName", userFile.getFileName());
                                                            mappedSource.put("filePath", userFile.getFilePath());
                                                            mappedSource.put("extendName", userFile.getExtendName() != null ? userFile.getExtendName() : "");
                                                            mappedSource.put("userFileId", userFile.getUserFileId());
                                                            mappedSource.put("fileId", userFile.getFileId() != null ? userFile.getFileId() : "");
                                                            mappedSource.put("previewable", isPreviewable(userFile.getExtendName()));
                                                        }
                                                    }
                                                } catch (Exception ex) {
                                                    log.warn("解析引用来源文件信息失败: ragflowDocId={}, error={}", ragflowDocId, ex.getMessage());
                                                }
                                            }
                                            mappedSources.add(mappedSource);
                                        }
                                        chatHistory.setSources(mappedSources.toJSONString());
                                        if (mappedSources.size() > 0) {
                                            safeSend(emitter, "sources", mappedSources.toJSONString(), emitterCompleted);
                                        }
                                    }
                                } catch (Exception e) {
                                    log.warn("解析引用来源失败", e);
                                }
                            }

                            chatHistoryService.save(chatHistory);
                            baseMapper.incrementMessageCount(sessionId);

                            safeSend(emitter, "done", chatHistory.getChatId(), emitterCompleted);
                            safeComplete(emitter, emitterCompleted);
                        } catch (Exception e) {
                            log.error("保存聊天记录失败", e);
                            safeSend(emitter, "error", "保存聊天记录失败", emitterCompleted);
                            safeCompleteWithError(emitter, e, emitterCompleted);
                        }
                    }
                );

            } catch (Exception e) {
                log.error("聊天处理失败", e);
                safeSend(emitter, "error", e.getMessage(), emitterCompleted);
                safeCompleteWithError(emitter, e, emitterCompleted);
            }
        });

        return emitter;
    }
    
    private List<Map<String, String>> buildConversationHistory(String sessionId, int maxMessages) {
        List<Map<String, String>> history = new ArrayList<>();
        
        try {
            List<ChatHistory> chatHistories = chatHistoryService.listBySessionId(sessionId);
            
            int startIndex = Math.max(0, chatHistories.size() - maxMessages);
            for (int i = startIndex; i < chatHistories.size(); i++) {
                ChatHistory chat = chatHistories.get(i);
                
                Map<String, String> userMessage = new HashMap<>();
                userMessage.put("role", "user");
                userMessage.put("content", chat.getQuestion());
                history.add(userMessage);
                
                Map<String, String> assistantMessage = new HashMap<>();
                assistantMessage.put("role", "assistant");
                assistantMessage.put("content", chat.getAnswer());
                history.add(assistantMessage);
            }
        } catch (Exception e) {
            log.warn("构建对话历史失败: sessionId={}", sessionId, e);
        }
        
        return history;
    }

    private static final java.util.Set<String> PREVIEWABLE_EXTENSIONS = java.util.Set.of(
            "png", "jpg", "jpeg", "gif", "svg",
            "doc", "docx", "xls", "xlsx", "ppt", "pptx",
            "pdf",
            "c", "cpp", "c++", "cs", "m", "go", "kt", "css", "less", "php", "bat",
            "py", "properties", "r", "rs", "scss", "sass", "sh", "styl", "xml", "html",
            "http", "conf", "java", "js", "ts", "json", "jsp", "txt", "vue", "sql", "swift", "yml", "yaml",
            "md", "markdown",
            "mp4", "mp3", "flac"
    );

    private boolean isPreviewable(String extendName) {
        if (extendName == null || extendName.isEmpty()) {
            return false;
        }
        return PREVIEWABLE_EXTENSIONS.contains(extendName.toLowerCase());
    }

    private void safeSend(SseEmitter emitter, String eventName, Object data, boolean[] emitterCompleted) {
        if (emitterCompleted[0]) return;
        try {
            emitter.send(SseEmitter.event().name(eventName).data(data));
        } catch (Exception e) {
            emitterCompleted[0] = true;
            log.warn("SSE发送失败(event={}): {}", eventName, e.getMessage());
        }
    }

    private void safeComplete(SseEmitter emitter, boolean[] emitterCompleted) {
        if (emitterCompleted[0]) return;
        try {
            emitterCompleted[0] = true;
            emitter.complete();
        } catch (Exception e) {
            log.warn("SSE complete失败: {}", e.getMessage());
        }
    }

    private void safeCompleteWithError(SseEmitter emitter, Exception error, boolean[] emitterCompleted) {
        if (emitterCompleted[0]) return;
        try {
            emitterCompleted[0] = true;
            emitter.completeWithError(error);
        } catch (Exception e) {
            log.warn("SSE completeWithError失败: {}", e.getMessage());
        }
    }

    public ChatSession createSession(String userId, String kbId, String title) {
        KnowledgeBase kb = knowledgeBaseMapper.selectById(kbId);
        if (kb == null) {
            throw new RuntimeException("知识库不存在");
        }

        boolean needCreateAssistant = false;
        if (kb.getRagflowChatId() == null || kb.getRagflowChatId().isEmpty()) {
            needCreateAssistant = true;
        } else {
            try {
                com.alibaba.fastjson2.JSONObject assistantInfo = ragflowApiClient.getChatAssistant(kb.getRagflowChatId());
                if (assistantInfo == null) {
                    needCreateAssistant = true;
                    log.info("createSession()检测到Assistant在RAGFlow中不存在(kbId={}, ragflowChatId={})，需要重建", kbId, kb.getRagflowChatId());
                }
            } catch (Exception e) {
                needCreateAssistant = true;
                log.warn("createSession()验证Assistant是否存在时异常(kbId={}, ragflowChatId={})，将尝试重建: {}", kbId, kb.getRagflowChatId(), e.getMessage());
            }
        }

        if (needCreateAssistant) {
            if (kb.getRagflowDatasetId() == null || kb.getRagflowDatasetId().isEmpty()) {
                throw new RuntimeException("该知识库尚未同步到RAGFlow，请联系管理员");
            }

            try {
                String ragflowChatId = ragflowApiClient.createChatAssistant(
                    kb.getName(),
                    kb.getRagflowDatasetId(),
                    kb.getLlmModel(),
                    kb.getPromptTemplate()
                );

                if (ragflowChatId != null && !ragflowChatId.isEmpty()) {
                    kb.setRagflowChatId(ragflowChatId);
                    kb.setStatus("ready");
                    kb.setUpdateTime(DateUtil.getCurrentTime());
                    knowledgeBaseMapper.updateById(kb);
                    log.info("创建会话时自动创建Chat Assistant成功: kbId={}, chatId={}, assistantName={}", kb.getKbId(), ragflowChatId, kb.getName());
                } else {
                    throw new RuntimeException("该知识库尚未解析任何文件，请先上传并解析文件后再进行问答");
                }
            } catch (RuntimeException e) {
                String errorMsg = e.getMessage();
                // If creation failed due to model issue, retry without specifying model
                if (errorMsg != null && errorMsg.contains("doesn't exist")) {
                    log.warn("创建Assistant因模型问题失败，尝试使用RAGFlow默认模型重建: kbId={}, error={}", kb.getKbId(), errorMsg);
                    try {
                        String ragflowChatId = ragflowApiClient.createChatAssistant(
                            kb.getName(),
                            kb.getRagflowDatasetId(),
                            null,  // 不指定模型，使用RAGFlow默认模型
                            kb.getPromptTemplate()
                        );
                        if (ragflowChatId != null && !ragflowChatId.isEmpty()) {
                            kb.setRagflowChatId(ragflowChatId);
                            kb.setStatus("ready");
                            kb.setUpdateTime(DateUtil.getCurrentTime());
                            knowledgeBaseMapper.updateById(kb);
                            log.info("使用默认模型创建Chat Assistant成功: kbId={}, chatId={}", kb.getKbId(), ragflowChatId);
                        }
                    } catch (Exception retryEx) {
                        log.error("使用默认模型创建Assistant也失败: kbId={}", kb.getKbId(), retryEx);
                        throw new RuntimeException("知识库Chat Assistant创建失败(模型不可用): " + retryEx.getMessage());
                    }
                } else if (errorMsg != null && (errorMsg.contains("doesn't own parsed file") || errorMsg.contains("没有已解析的文件"))) {
                    throw new RuntimeException("该知识库尚未解析任何文件，请先上传并解析文件后再进行问答");
                } else {
                    throw e;
                }
            } catch (Exception e) {
                log.warn("创建会话时自动创建Chat Assistant失败: kbId={}, error={}", kb.getKbId(), e.getMessage());
                throw new RuntimeException("知识库Chat Assistant创建失败: " + e.getMessage());
            }
        }

        String ragflowSessionId;
        try {
            ragflowSessionId = ragflowApiClient.createRagflowSession(kb.getRagflowChatId());
            log.info("为会话创建RAGFlow Session: ragflowChatId={}, ragflowSessionId={}", kb.getRagflowChatId(), ragflowSessionId);
        } catch (Exception e) {
            log.error("创建RAGFlow Session失败: kbId={}, ragflowChatId={}", kb.getKbId(), kb.getRagflowChatId(), e);
            throw new RuntimeException("创建对话会话失败: " + e.getMessage());
        }

        ChatSession session = new ChatSession();
        session.setUserId(userId);
        session.setKbId(kbId);
        session.setTitle(title);
        session.setMessageCount(0);
        session.setPinned(false);
        session.setCreateTime(DateUtil.getCurrentTime());
        session.setUpdateTime(DateUtil.getCurrentTime());
        session.setRagflowSessionId(ragflowSessionId);
        save(session);
        return session;
    }

    public List<ChatSession> listByUserId(String userId) {
        return baseMapper.selectByUserId(userId);
    }

    public List<ChatSession> listByUserIdAndKbId(String userId, String kbId) {
        return baseMapper.selectByUserIdAndKbId(userId, kbId);
    }

    public void updateSessionTitle(String sessionId, String title) {
        baseMapper.updateTitle(sessionId, title);
    }

    public void updateSessionPinned(String sessionId, boolean pinned) {
        baseMapper.updatePinned(sessionId, pinned);
    }

    public void deleteSession(String sessionId) {
        ChatSession session = baseMapper.selectById(sessionId);
        if (session == null) {
            log.warn("删除会话失败：会话不存在, sessionId={}", sessionId);
            return;
        }

        try {
            String ragflowSessionId = session.getRagflowSessionId();
            String kbId = session.getKbId();
            if (ragflowSessionId != null && !ragflowSessionId.isEmpty() && kbId != null && !kbId.isEmpty()) {
                KnowledgeBase kb = knowledgeBaseMapper.selectById(kbId);
                if (kb != null && kb.getRagflowChatId() != null && !kb.getRagflowChatId().isEmpty()) {
                    boolean deleted = ragflowApiClient.deleteRagflowSession(
                            kb.getRagflowChatId(), Collections.singletonList(ragflowSessionId));
                    if (deleted) {
                        log.info("删除RAGFlow Session成功: sessionId={}, ragflowSessionId={}", sessionId, ragflowSessionId);
                    } else {
                        log.warn("删除RAGFlow Session失败: sessionId={}, ragflowSessionId={}", sessionId, ragflowSessionId);
                    }
                }
            }
        } catch (Exception e) {
            log.error("删除RAGFlow Session异常: sessionId={}", sessionId, e);
        }

        try {
            List<ChatHistory> historyList = chatHistoryService.listBySessionId(sessionId);
            if (historyList != null && !historyList.isEmpty()) {
                List<String> historyIds = historyList.stream()
                        .map(ChatHistory::getChatId)
                        .collect(Collectors.toList());
                chatHistoryService.removeByIds(historyIds);
                log.info("删除会话关联聊天记录: sessionId={}, count={}", sessionId, historyIds.size());
            }
        } catch (Exception e) {
            log.error("删除会话关联聊天记录异常: sessionId={}", sessionId, e);
        }

        try {
            removeById(sessionId);
            log.info("删除会话记录成功: sessionId={}", sessionId);
        } catch (Exception e) {
            log.error("删除会话记录异常: sessionId={}", sessionId, e);
        }
    }
}
