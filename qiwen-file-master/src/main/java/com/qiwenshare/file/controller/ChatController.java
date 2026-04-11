package com.qiwenshare.file.controller;

import com.qiwenshare.common.result.RestResult;
import com.qiwenshare.common.util.security.JwtUser;
import com.qiwenshare.common.util.security.SessionUtil;
import com.qiwenshare.file.domain.ChatHistory;
import com.qiwenshare.file.domain.ChatSession;
import com.qiwenshare.file.service.ChatHistoryService;
import com.qiwenshare.file.service.ChatService;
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

    @PostMapping(produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "提交问题（流式响应）")
    public SseEmitter chat(@RequestBody Map<String, String> request) {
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

        String sessionId = request.get("sessionId");
        String kbId = request.get("kbId");
        String question = request.get("question");

        return chatService.chat(sessionId, kbId, question, jwtUser.getUserId());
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

        ChatSession chatSession = chatService.createSession(jwtUser.getUserId(), kbId, title);
        return RestResult.success().data(chatSession);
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
