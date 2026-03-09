package com.qiwenshare.file.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qiwenshare.file.domain.ChatHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ChatHistoryMapper extends BaseMapper<ChatHistory> {

    @Select("SELECT * FROM chat_history WHERE session_id = #{sessionId} ORDER BY create_time ASC")
    List<ChatHistory> selectBySessionId(@Param("sessionId") String sessionId);

    @Select("SELECT * FROM chat_history WHERE user_id = #{userId} ORDER BY create_time DESC LIMIT #{limit}")
    List<ChatHistory> selectRecentByUserId(@Param("userId") String userId, @Param("limit") int limit);

    @Update("UPDATE chat_history SET rating = #{rating}, helpful = #{helpful} WHERE chat_id = #{chatId}")
    int updateRating(@Param("chatId") String chatId, @Param("rating") Integer rating, @Param("helpful") Boolean helpful);

    @Select("SELECT COUNT(*) FROM chat_history WHERE session_id = #{sessionId}")
    int countBySessionId(@Param("sessionId") String sessionId);
}
