package com.qiwenshare.file.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qiwenshare.file.domain.UserChatConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Delete;

import java.util.List;

@Mapper
public interface UserChatConfigMapper extends BaseMapper<UserChatConfig> {

    @Select("SELECT * FROM user_chat_config WHERE user_id = #{userId}")
    List<UserChatConfig> selectByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM user_chat_config WHERE user_id = #{userId} AND config_key = #{configKey}")
    UserChatConfig selectByUserIdAndKey(@Param("userId") Long userId, @Param("configKey") String configKey);

    @Delete("DELETE FROM user_chat_config WHERE user_id = #{userId} AND config_key = #{configKey}")
    int deleteByUserIdAndKey(@Param("userId") Long userId, @Param("configKey") String configKey);
}
