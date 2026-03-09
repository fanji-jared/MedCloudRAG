package com.qiwenshare.file.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qiwenshare.file.domain.SystemConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SystemConfigMapper extends BaseMapper<SystemConfig> {

    @Select("SELECT * FROM system_config WHERE config_group = #{configGroup}")
    List<SystemConfig> selectByGroup(@Param("configGroup") String configGroup);

    @Select("SELECT * FROM system_config WHERE config_group = #{configGroup} AND config_key = #{configKey}")
    SystemConfig selectByGroupAndKey(@Param("configGroup") String configGroup, @Param("configKey") String configKey);

    @Select("SELECT config_value FROM system_config WHERE config_group = #{configGroup} AND config_key = #{configKey}")
    String getConfigValue(@Param("configGroup") String configGroup, @Param("configKey") String configKey);
}
