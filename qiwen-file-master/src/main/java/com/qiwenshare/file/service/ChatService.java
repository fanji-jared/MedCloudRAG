package com.qiwenshare.file.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qiwenshare.common.util.DateUtil;
import com.qiwenshare.file.client.RAGFlowApiClient;
import com.qiwenshare.file.domain.ChatHistory;
import com.qiwenshare.file.domain.ChatSession;
import com.qiwenshare.file.domain.KnowledgeBase;
import com.qiwenshare.file.mapper.ChatHistoryMapper;
import com.qiwenshare.file.mapper.ChatSessionMapper;
import com.qiwenshare.file.mapper.KnowledgeBaseMapper;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.annotation.Resource;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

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

    private final ExecutorService executor = Executors.newCachedThreadPool();

    public SseEmitter chat(String sessionId, String kbId, String question, String userId) {
        return chat(sessionId, kbId, question, userId, null);
    }

    public SseEmitter chat(String sessionId, String kbId, String question, String userId, Map<String, Object> inferenceParams) {
        SseEmitter emitter = new SseEmitter(120000L);

        executor.execute(() -> {
            try {
                emitter.send(SseEmitter.event().name("start").data(sessionId));

                long startTime = System.currentTimeMillis();

                KnowledgeBase kb = knowledgeBaseMapper.selectById(kbId);
                if (kb == null) {
                    emitter.send(SseEmitter.event().name("error").data("知识库不存在"));
                    emitter.complete();
                    return;
                }

                if (!kbPermissionService.canAccessKb(kbId, userId)) {
                    emitter.send(SseEmitter.event().name("error").data("您没有权限访问该知识库"));
                    emitter.complete();
                    return;
                }

                if (kb.getRagflowChatId() == null || kb.getRagflowChatId().isEmpty()) {
                    emitter.send(SseEmitter.event().name("error").data("知识库未配置Chat Assistant"));
                    emitter.complete();
                    return;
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
                        emitter.send(SseEmitter.event().name("error").data("创建对话会话失败: " + e.getMessage()));
                        emitter.complete();
                        return;
                    }
                }

                String model = kb.getLlmModel() != null ? kb.getLlmModel() :
                    systemConfigService.getConfigValue("ragflow", "default_llm_model");

                StringBuilder answerBuilder = new StringBuilder();
                StringBuilder sourcesBuilder = new StringBuilder();
                String finalRagflowSessionId = ragflowSessionId;

                Map<String, Object> effectiveInferenceParams = inferenceParams;

                if (effectiveInferenceParams == null || effectiveInferenceParams.isEmpty()) {
                    effectiveInferenceParams = new HashMap<>();
                }

                ragflowApiClient.chatCompletionsStream(
                    kb.getRagflowChatId(), question, finalRagflowSessionId,
                    effectiveInferenceParams,
                    incrementalAnswer -> {
                        try {
                            answerBuilder.append(incrementalAnswer);
                            emitter.send(SseEmitter.event().name("chunk").data(incrementalAnswer));
                        } catch (IOException e) {
                            log.error("发送SSE消息失败", e);
                        }
                    },
                    sources -> sourcesBuilder.append(sources),
                    error -> {
                        try {
                            emitter.send(SseEmitter.event().name("error").data(error));
                            emitter.complete();
                        } catch (IOException e) {
                            log.error("发送错误消息失败", e);
                        }
                    },
                    () -> {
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
                                        chatHistory.setSources(reference.getJSONArray("chunks").toJSONString());
                                    }
                                } catch (Exception e) {
                                    log.warn("解析引用来源失败", e);
                                }
                            }

                            chatHistoryService.save(chatHistory);
                            baseMapper.incrementMessageCount(sessionId);

                            emitter.send(SseEmitter.event().name("done").data(chatHistory.getChatId()));
                            emitter.complete();
                        } catch (Exception e) {
                            log.error("保存聊天记录失败", e);
                            try {
                                emitter.send(SseEmitter.event().name("error").data("保存聊天记录失败"));
                                emitter.completeWithError(e);
                            } catch (IOException ioException) {
                                log.error("发送错误消息失败", ioException);
                            }
                        }
                    }
                );

            } catch (Exception e) {
                log.error("聊天处理失败", e);
                try {
                    emitter.send(SseEmitter.event().name("error").data(e.getMessage()));
                    emitter.completeWithError(e);
                } catch (IOException ioException) {
                    log.error("发送错误消息失败", ioException);
                }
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

    public ChatSession createSession(String userId, String kbId, String title) {
        ChatSession session = new ChatSession();
        session.setUserId(userId);
        session.setKbId(kbId);
        session.setTitle(title);
        session.setMessageCount(0);
        session.setPinned(false);
        session.setCreateTime(DateUtil.getCurrentTime());
        session.setUpdateTime(DateUtil.getCurrentTime());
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
        removeById(sessionId);
    }
}
