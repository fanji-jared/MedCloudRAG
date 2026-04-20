package com.qiwenshare.file.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qiwenshare.file.domain.SystemConfig;
import com.qiwenshare.file.mapper.SystemConfigMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SystemConfigService extends ServiceImpl<SystemConfigMapper, SystemConfig> {

    @Resource
    private SystemConfigMapper systemConfigMapper;

    public Map<String, String> getConfigsByGroup(String group) {
        List<SystemConfig> configs = systemConfigMapper.selectByGroup(group);
        Map<String, String> result = new HashMap<>();
        if (configs != null) {
            for (SystemConfig config : configs) {
                if (config != null && config.getConfigKey() != null) {
                    result.put(config.getConfigKey(), config.getConfigValue() != null ? config.getConfigValue() : "");
                }
            }
        }
        return result;
    }

    public String getConfigValue(String group, String key) {
        return systemConfigMapper.getConfigValue(group, key);
    }

    public Map<String, String> getAllConfigs() {
        List<SystemConfig> configs = list();
        Map<String, String> result = new HashMap<>();
        for (SystemConfig config : configs) {
            result.put(config.getConfigGroup() + "." + config.getConfigKey(), config.getConfigValue());
        }
        return result;
    }

    public void setConfigValue(String group, String key, String value) {
        SystemConfig config = systemConfigMapper.selectByGroupAndKey(group, key);
        if (config != null) {
            config.setConfigValue(value);
            systemConfigMapper.updateById(config);
        }
    }

    public SystemConfig getConfigByGroupAndKey(String group, String key) {
        return systemConfigMapper.selectByGroupAndKey(group, key);
    }

    public void saveOrUpdateConfig(SystemConfig config) {
        systemConfigMapper.insertOrUpdate(config);
    }
}
