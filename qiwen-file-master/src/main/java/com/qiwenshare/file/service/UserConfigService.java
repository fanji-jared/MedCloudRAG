package com.qiwenshare.file.service;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qiwenshare.common.util.DateUtil;
import com.qiwenshare.file.domain.KnowledgeBase;
import com.qiwenshare.file.domain.UserChatConfig;
import com.qiwenshare.file.mapper.UserChatConfigMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

@Slf4j
@Service
public class UserConfigService extends ServiceImpl<UserChatConfigMapper, UserChatConfig> {

    @Resource
    private UserChatConfigMapper userChatConfigMapper;

    @Resource
    private SystemConfigService systemConfigService;

    @Resource
    private KnowledgeBaseService knowledgeBaseService;

    public String getUserConfig(Long userId, String configKey) {
        UserChatConfig config = userChatConfigMapper.selectByUserIdAndKey(userId, configKey);
        return config != null ? config.getConfigValue() : null;
    }

    public Map<String, String> getUserConfigs(Long userId) {
        List<UserChatConfig> configs = userChatConfigMapper.selectByUserId(userId);
        Map<String, String> result = new HashMap<>();
        for (UserChatConfig config : configs) {
            result.put(config.getConfigKey(), config.getConfigValue());
        }
        return result;
    }

    public boolean saveUserConfig(Long userId, String configKey, String configValue) {
        try {
            String now = DateUtil.getCurrentTime();
            UserChatConfig existing = userChatConfigMapper.selectByUserIdAndKey(userId, configKey);
            if (existing != null) {
                existing.setConfigValue(configValue);
                existing.setUpdateTime(now);
                return updateById(existing);
            } else {
                UserChatConfig newConfig = new UserChatConfig();
                newConfig.setUserId(userId);
                newConfig.setConfigKey(configKey);
                newConfig.setConfigValue(configValue);
                newConfig.setConfigGroup("user_prefs");
                newConfig.setCreateTime(now);
                newConfig.setUpdateTime(now);
                return save(newConfig);
            }
        } catch (Exception e) {
            log.error("保存用户配置失败: userId={}, configKey={}", userId, configKey, e);
            return false;
        }
    }

    public boolean deleteUserConfig(Long userId, String configKey) {
        try {
            int deleted = userChatConfigMapper.deleteByUserIdAndKey(userId, configKey);
            return deleted > 0;
        } catch (Exception e) {
            log.error("删除用户配置失败: userId={}, configKey={}", userId, configKey, e);
            return false;
        }
    }

    public Map<String, Object> getMergedChatParams(String kbId, Long userId) {
        Map<String, Object> merged = new LinkedHashMap<>();

        Map<String, String> systemDefaults = systemConfigService.getConfigsByGroup("rag_defaults");
        if (systemDefaults != null && !systemDefaults.isEmpty()) {
            merged.putAll(systemDefaults);
            log.debug("加载系统默认配置: {} 项", systemDefaults.size());
        } else {
            putDefaultValues(merged);
            log.info("使用硬编码默认值");
        }

        if (kbId != null && !kbId.isEmpty()) {
            KnowledgeBase kb = knowledgeBaseService.getById(kbId);
            if (kb != null && kb.getChatConfig() != null && !kb.getChatConfig().isEmpty()) {
                Map<String, Object> kbConfig = parseJsonToMap(kb.getChatConfig());
                if (!kbConfig.isEmpty()) {
                    merged.putAll(kbConfig);
                    log.debug("应用知识库配置覆盖: {} 项", kbConfig.size());
                }
            }
        }

        if (userId != null) {
            List<UserChatConfig> userConfigs = userChatConfigMapper.selectByUserId(userId);
            for (UserChatConfig uc : userConfigs) {
                merged.put(uc.getConfigKey(), uc.getConfigValue());
            }
            if (!userConfigs.isEmpty()) {
                log.debug("应用用户配置覆盖: {} 项", userConfigs.size());
            }
        }

        log.info("参数合并完成: 知识库={}, 用户={}, 最终参数数={}", kbId, userId, merged.size());
        return merged;
    }

    public List<String> getAdjustableParamKeys() {
        String whitelistValue = systemConfigService.getConfigValue("rag_defaults", "adjustable_param_whitelist");
        if (whitelistValue != null && !whitelistValue.isEmpty()) {
            try {
                return JSON.parseArray(whitelistValue, String.class);
            } catch (Exception e) {
                log.warn("解析可调整参数白名单失败，使用默认值: {}", e.getMessage());
            }
        }
        return Arrays.asList(
            "temperature",
            "top_p",
            "max_tokens",
            "top_k",
            "llm_top_k",
            "freedom_level",
            "llm_model",
            "llm_provider",
            "llm_api_key",
            "llm_base_url",
            "prompt_template",
            "description",
            "opener",
            "empty_response",
            "top_n",
            "similarity_threshold",
            "vector_similarity_weight",
            "quick_question_mode",
            "quick_questions"
        );
    }

    private void putDefaultValues(Map<String, Object> map) {
        map.put("temperature", "0.7");
        map.put("top_p", "0.9");
        map.put("max_tokens", "4096");
        map.put("top_k", "5");
        map.put("chunk_size", "512");
        map.put("freedom_level", "medium");
    }

    private Map<String, Object> parseJsonToMap(String jsonStr) {
        try {
            return JSON.parseObject(jsonStr, Map.class);
        } catch (Exception e) {
            log.warn("JSON解析失败: {}", jsonStr, e);
            return Collections.emptyMap();
        }
    }
}
