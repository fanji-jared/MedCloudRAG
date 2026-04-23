package com.qiwenshare.file.controller;

import com.qiwenshare.common.result.RestResult;
import com.qiwenshare.common.util.security.JwtUser;
import com.qiwenshare.common.util.security.SessionUtil;
import com.qiwenshare.file.domain.ChatHistory;
import com.qiwenshare.file.domain.ChatSession;
import com.qiwenshare.file.domain.KnowledgeBase;
import com.qiwenshare.file.domain.user.UserBean;
import com.qiwenshare.file.service.ChatHistoryService;
import com.qiwenshare.file.service.ChatService;
import com.qiwenshare.file.service.KnowledgeBaseService;
import com.qiwenshare.file.service.SystemConfigService;
import com.qiwenshare.file.service.UserService;
import com.alibaba.fastjson2.JSON;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/chat")
@Tag(name = "chat", description = "智能问答接口")
public class ChatController {

    @Resource
    private ChatService chatService;

    @Resource
    private ChatHistoryService chatHistoryService;

    @Resource
    private KnowledgeBaseService knowledgeBaseService;

    @Resource
    private SystemConfigService systemConfigService;

    @Resource
    private UserService userService;

    @GetMapping("/ensure-assistant")
    @Operation(summary = "确保知识库的Chat Assistant存在，不存在则创建")
    public RestResult<Map<String, Object>> ensureAssistant(@RequestParam String kbId) {
        JwtUser jwtUser = SessionUtil.getSession();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }

        KnowledgeBase kb = knowledgeBaseService.getById(kbId);
        if (kb == null) {
            return RestResult.fail().message("知识库不存在");
        }

        Map<String, Object> result = new HashMap<>();
        boolean created = false;
        String ragflowChatId = kb.getRagflowChatId();

        boolean needCreate = false;
        if (ragflowChatId == null || ragflowChatId.isEmpty()) {
            needCreate = true;
        } else {
            try {
                com.alibaba.fastjson2.JSONObject assistantInfo = chatService.getRagflowApiClient().getChatAssistant(ragflowChatId);
                if (assistantInfo == null) {
                    needCreate = true;
                    log.info("知识库 {} 的Assistant在RAGFlow中不存在(ragflowChatId={})，需要重建", kbId, ragflowChatId);
                }
            } catch (Exception e) {
                needCreate = true;
                log.warn("验证知识库 {} 的Assistant是否存在时异常(ragflowChatId={})，将尝试重建: {}", kbId, ragflowChatId, e.getMessage());
            }
        }

        if (needCreate) {
            try {
                ragflowChatId = knowledgeBaseService.createChatAssistantForExistingKb(kb);
                if (ragflowChatId != null && !ragflowChatId.isEmpty()) {
                    kb.setRagflowChatId(ragflowChatId);
                    knowledgeBaseService.updateById(kb);
                    created = true;
                } else {
                    return RestResult.fail().message("创建Chat Assistant失败，RAGFlow返回空ID");
                }
            } catch (Exception e) {
                log.error("为知识库 {} 创建Chat Assistant失败: {}", kbId, e.getMessage());
                return RestResult.fail().message("创建Chat Assistant失败: " + e.getMessage());
            }
        }

        result.put("created", created);
        result.put("ragflowChatId", ragflowChatId);
        result.put("kbId", kbId);
        result.put("kbName", kb.getName());
        return RestResult.success().data(result);
    }

    @GetMapping("/adjustable-params")
    @Operation(summary = "获取当前用户可调整的推理参数")
    public RestResult<Map<String, Object>> getAdjustableParams() {
        JwtUser jwtUser = SessionUtil.getSession();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }

        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> params = new ArrayList<>();

        UserBean user = userService.getById(jwtUser.getUserId());
        String role = (user != null && user.getRole() != null) ? user.getRole() : "patient";

        if ("admin".equals(role) || "doctor".equals(role)) {
            Map<String, Object> temperature = new HashMap<>();
            temperature.put("key", "temperature");
            temperature.put("label", "Temperature");
            temperature.put("type", "slider");
            temperature.put("min", 0);
            temperature.put("max", 2);
            temperature.put("step", 0.1);
            temperature.put("default", 0.7);
            params.add(temperature);

            Map<String, Object> topP = new HashMap<>();
            topP.put("key", "top_p");
            topP.put("label", "Top-P");
            topP.put("type", "slider");
            topP.put("min", 0);
            topP.put("max", 1);
            topP.put("step", 0.05);
            topP.put("default", 0.9);
            params.add(topP);

            Map<String, Object> maxTokens = new HashMap<>();
            maxTokens.put("key", "max_tokens");
            maxTokens.put("label", "Max Tokens");
            maxTokens.put("type", "number");
            maxTokens.put("min", 1);
            maxTokens.put("max", 4096);
            maxTokens.put("default", 2048);
            params.add(maxTokens);
        }

        result.put("role", role);
        result.put("params", params);
        result.put("canAdjust", !params.isEmpty());

        return RestResult.success().data(result);
    }

    @PostMapping(produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "提交问题（流式响应）")
    public SseEmitter chat(@RequestBody Map<String, Object> request) {
        JwtUser jwtUser = SessionUtil.getSession();
        if (jwtUser == null) {
            SseEmitter emitter = new SseEmitter();
            try {
                emitter.send(SseEmitter.event().name("error").data("用户未登录"));
                emitter.complete();
            } catch (Exception e) {
                log.error("发送错误消息失败", e);
            }
            return emitter;
        }

        String sessionId = (String) request.get("sessionId");
        String kbId = (String) request.get("kbId");
        String question = (String) request.get("question");

        Map<String, Object> inferenceParams = null;
        Object inferenceParamsObj = request.get("inferenceParams");
        if (inferenceParamsObj instanceof Map) {
            inferenceParams = (Map<String, Object>) inferenceParamsObj;
        } else if (inferenceParamsObj instanceof String) {
            try {
                inferenceParams = JSON.parseObject((String) inferenceParamsObj);
            } catch (Exception e) {
                log.warn("解析inferenceParams失败: {}", inferenceParamsObj, e);
            }
        }

        return chatService.chat(sessionId, kbId, question, jwtUser.getUserId(), inferenceParams);
    }

    @GetMapping("/kb-config")
    @Operation(summary = "获取知识库配置参数（含系统默认值回退）")
    public RestResult<Map<String, Object>> getKbConfig(@RequestParam String kbId) {
        Map<String, Object> result = new HashMap<>();

        Map<String, String> systemDefaults = new HashMap<>();
        systemDefaults.put("llmModel", systemConfigService.getConfigValue("ragflow", "default_llm_model"));
        systemDefaults.put("promptTemplate", systemConfigService.getConfigValue("ragflow", "default_prompt_template"));
        String defaultTopK = systemConfigService.getConfigValue("ragflow", "default_top_k");
        systemDefaults.put("topK", defaultTopK != null && !defaultTopK.isEmpty() ? defaultTopK : "5");
        result.put("systemDefaults", systemDefaults);

        KnowledgeBase kb = knowledgeBaseService.getById(kbId);
        if (kb != null) {
            Map<String, Object> kbConfig = new HashMap<>();
            kbConfig.put("llmModel", kb.getLlmModel() != null ? kb.getLlmModel() : systemDefaults.get("llmModel"));
            kbConfig.put("promptTemplate", kb.getPromptTemplate() != null ? kb.getPromptTemplate() : systemDefaults.get("promptTemplate"));
            kbConfig.put("topK", kb.getTopK() != null ? kb.getTopK() : Integer.parseInt(systemDefaults.get("topK")));
            result.put("kbConfig", kbConfig);
        }

        return RestResult.success().data(result);
    }

    @GetMapping("/history")
    @Operation(summary = "获取问答历史")
    public RestResult<Map<String, Object>> history(
            @RequestParam(required = false) String sessionId,
            @RequestParam(required = false, defaultValue = "1") Long currentPage,
            @RequestParam(required = false, defaultValue = "20") Long pageCount) {

        if (currentPage == null) currentPage = 1L;
        if (pageCount == null) pageCount = 20L;

        List<ChatHistory> list;
        if (sessionId != null && !sessionId.isEmpty()) {
            list = chatHistoryService.listBySessionId(sessionId);
        } else {
            list = new ArrayList<>();
        }

        int total = list.size();
        int start = (currentPage.intValue() - 1) * pageCount.intValue();
        int end = Math.min(start + pageCount.intValue(), total);
        List<ChatHistory> pageList = start < total ? list.subList(start, end) : new ArrayList<>();

        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("list", pageList);

        return RestResult.success().data(result);
    }

    @GetMapping("/sessions")
    @Operation(summary = "获取会话列表")
    public RestResult<Map<String, Object>> sessions(
            @RequestParam(required = false) String kbId,
            @RequestParam(required = false, defaultValue = "1") Long currentPage,
            @RequestParam(required = false, defaultValue = "10") Long pageCount) {

        if (currentPage == null) currentPage = 1L;
        if (pageCount == null) pageCount = 10L;

        JwtUser jwtUser = SessionUtil.getSession();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }

        String userId = jwtUser.getUserId();
        List<ChatSession> list;
        if (kbId != null && !kbId.isEmpty()) {
            list = chatService.listByUserIdAndKbId(userId, kbId);
        } else {
            list = chatService.listByUserId(userId);
        }

        int total = list.size();
        int start = (currentPage.intValue() - 1) * pageCount.intValue();
        int end = Math.min(start + pageCount.intValue(), total);
        List<ChatSession> pageList = list.subList(start, end);

        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("list", pageList);

        return RestResult.success().data(result);
    }

    @PostMapping("/session")
    @Operation(summary = "创建会话")
    public RestResult<ChatSession> createSession(@RequestBody Map<String, String> request) {
        JwtUser jwtUser = SessionUtil.getSession();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }

        String kbId = request.get("kbId");
        String title = request.get("title");

        try {
            ChatSession chatSession = chatService.createSession(jwtUser.getUserId(), kbId, title);
            return RestResult.success().data(chatSession);
        } catch (RuntimeException e) {
            log.warn("创建会话失败: kbId={}, error={}", kbId, e.getMessage());
            return RestResult.fail().message(e.getMessage());
        }
    }

    @DeleteMapping("/session/{sessionId}")
    @Operation(summary = "删除会话")
    public RestResult<Void> deleteSession(@PathVariable String sessionId) {
        chatService.deleteSession(sessionId);
        return RestResult.success();
    }

    @DeleteMapping("/history")
    @Operation(summary = "清空历史")
    public RestResult<Void> clearHistory(@RequestBody Map<String, String> request) {
        String sessionId = request.get("sessionId");
        List<ChatHistory> list = chatHistoryService.listBySessionId(sessionId);
        for (ChatHistory history : list) {
            chatHistoryService.removeById(history.getChatId());
        }
        return RestResult.success();
    }

    @PostMapping("/{chatId}/rating")
    @Operation(summary = "评价回答")
    public RestResult<Void> rateAnswer(
            @PathVariable String chatId,
            @RequestBody Map<String, Object> request) {

        Integer rating = (Integer) request.get("rating");
        Boolean helpful = (Boolean) request.get("helpful");

        chatHistoryService.updateRating(chatId, rating, helpful);
        return RestResult.success();
    }

    @PutMapping("/session/{sessionId}/title")
    @Operation(summary = "更新会话标题")
    public RestResult<Void> updateSessionTitle(
            @PathVariable String sessionId,
            @RequestBody Map<String, String> request) {

        String title = request.get("title");
        chatService.updateSessionTitle(sessionId, title);
        return RestResult.success();
    }

    @PutMapping("/session/{sessionId}/pinned")
    @Operation(summary = "更新会话置顶状态")
    public RestResult<Void> updateSessionPinned(
            @PathVariable String sessionId,
            @RequestBody Map<String, Boolean> request) {

        Boolean pinned = request.get("pinned");
        chatService.updateSessionPinned(sessionId, pinned);
        return RestResult.success();
    }
}
