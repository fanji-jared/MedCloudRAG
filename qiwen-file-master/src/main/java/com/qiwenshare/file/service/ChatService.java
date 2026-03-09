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
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.annotation.Resource;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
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

    private final ExecutorService executor = Executors.newCachedThreadPool();

    public SseEmitter chat(String sessionId, String kbId, String question, String userId) {
        SseEmitter emitter = new SseEmitter(60000L);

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

                StringBuilder answerBuilder = new StringBuilder();
                
                ragflowApiClient.chat(kb.getRagflowDatasetId(), question, chunk -> {
                    try {
                        answerBuilder.append(chunk);
                        emitter.send(SseEmitter.event().name("chunk").data(chunk));
                    } catch (IOException e) {
                        log.error("发送SSE消息失败", e);
                    }
                });

                long endTime = System.currentTimeMillis();
                String answer = answerBuilder.toString();

                ChatHistory history = new ChatHistory();
                history.setSessionId(sessionId);
                history.setUserId(userId);
                history.setKbId(kbId);
                history.setQuestion(question);
                history.setAnswer(answer);
                history.setModelUsed(kb.getLlmModel());
                history.setResponseTime(BigDecimal.valueOf((endTime - startTime) / 1000.0));
                history.setCreateTime(DateUtil.getCurrentTime());
                chatHistoryService.save(history);

                baseMapper.incrementMessageCount(sessionId);

                emitter.send(SseEmitter.event().name("done").data(history.getChatId()));
                emitter.complete();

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
