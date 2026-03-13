package com.qiwenshare.file.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qiwenshare.file.domain.SystemConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Insert;

import java.util.List;

@Mapper
public interface SystemConfigMapper extends BaseMapper<SystemConfig> {

    @Select("SELECT * FROM system_config WHERE config_group = #{configGroup}")
    List<SystemConfig> selectByGroup(@Param("configGroup") String configGroup);

    @Select("SELECT * FROM system_config WHERE config_group = #{configGroup} AND config_key = #{configKey}")
    SystemConfig selectByGroupAndKey(@Param("configGroup") String configGroup, @Param("configKey") String configKey);

    @Select("SELECT config_value FROM system_config WHERE config_group = #{configGroup} AND config_key = #{configKey}")
    String getConfigValue(@Param("configGroup") String configGroup, @Param("configKey") String configKey);

    @Insert("INSERT INTO system_config (config_group, config_key, config_value, config_desc, create_time, update_time) " +
            "VALUES (#{configGroup}, #{configKey}, #{configValue}, #{configDesc}, #{createTime}, #{updateTime}) " +
            "ON DUPLICATE KEY UPDATE config_value = #{configValue}, config_desc = #{configDesc}, update_time = #{updateTime}")
    int insertOrUpdate(SystemConfig config);
}
