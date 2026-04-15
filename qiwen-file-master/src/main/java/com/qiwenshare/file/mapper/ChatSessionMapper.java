package com.qiwenshare.file.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qiwenshare.file.domain.ChatSession;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ChatSessionMapper extends BaseMapper<ChatSession> {

    @Select("SELECT session_id as sessionId, user_id as userId, kb_id as kbId, title, message_count as messageCount, pinned, create_time as createTime, update_time as updateTime, ragflow_session_id as ragflowSessionId FROM chat_session WHERE user_id = #{userId} ORDER BY pinned DESC, update_time DESC")
    List<ChatSession> selectByUserId(@Param("userId") String userId);

    @Select("SELECT session_id as sessionId, user_id as userId, kb_id as kbId, title, message_count as messageCount, pinned, create_time as createTime, update_time as updateTime, ragflow_session_id as ragflowSessionId FROM chat_session WHERE user_id = #{userId} AND kb_id = #{kbId} ORDER BY pinned DESC, update_time DESC")
    List<ChatSession> selectByUserIdAndKbId(@Param("userId") String userId, @Param("kbId") String kbId);

    @Update("UPDATE chat_session SET message_count = message_count + 1, update_time = NOW() WHERE session_id = #{sessionId}")
    int incrementMessageCount(@Param("sessionId") String sessionId);

    @Update("UPDATE chat_session SET title = #{title}, update_time = NOW() WHERE session_id = #{sessionId}")
    int updateTitle(@Param("sessionId") String sessionId, @Param("title") String title);

    @Update("UPDATE chat_session SET pinned = #{pinned} WHERE session_id = #{sessionId}")
    int updatePinned(@Param("sessionId") String sessionId, @Param("pinned") boolean pinned);
}
