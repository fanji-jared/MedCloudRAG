package com.qiwenshare.file.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qiwenshare.file.domain.ChatHistory;
import com.qiwenshare.file.mapper.ChatHistoryMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class ChatHistoryService extends ServiceImpl<ChatHistoryMapper, ChatHistory> {

    @Resource
    private ChatHistoryMapper chatHistoryMapper;

    public List<ChatHistory> listBySessionId(String sessionId) {
        return chatHistoryMapper.selectBySessionId(sessionId);
    }

    public List<ChatHistory> listRecentByUserId(String userId, int limit) {
        return chatHistoryMapper.selectRecentByUserId(userId, limit);
    }

    public void updateRating(String chatId, Integer rating, Boolean helpful) {
        chatHistoryMapper.updateRating(chatId, rating, helpful);
    }

    public int countBySessionId(String sessionId) {
        return chatHistoryMapper.countBySessionId(sessionId);
    }
}
