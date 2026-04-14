package com.qiwenshare.file.controller;

import com.qiwenshare.common.result.RestResult;
import com.qiwenshare.common.util.DateUtil;
import com.qiwenshare.file.domain.SystemConfig;
import com.qiwenshare.file.service.SystemConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;

@Slf4j
@RestController
@RequestMapping("/api/admin/system-config")
@Tag(name = "system-config", description = "系统配置接口")
public class SystemConfigController {

    @Resource
    private SystemConfigService systemConfigService;

    @GetMapping("/group/{group}")
    @Operation(summary = "获取指定分组的所有配置")
    public RestResult<Map<String, String>> getConfigsByGroup(@PathVariable String group) {
        try {
            Map<String, String> configs = systemConfigService.getConfigsByGroup(group);
            return RestResult.success().data(configs);
        } catch (Exception e) {
            log.error("获取分组配置失败: {}", group, e);
            return RestResult.fail().message("获取分组配置失败");
        }
    }

    @PostMapping("/save")
    @Operation(summary = "保存或更新配置项")
    public RestResult<Void> saveConfig(@RequestBody SystemConfig config) {
        try {
            String now = DateUtil.getCurrentTime();
            if (config.getCreateTime() == null) {
                config.setCreateTime(now);
            }
            config.setUpdateTime(now);
            systemConfigService.saveOrUpdateConfig(config);
            return RestResult.success();
        } catch (Exception e) {
            log.error("保存配置失败: {}.{}", config.getConfigGroup(), config.getConfigKey(), e);
            return RestResult.fail().message("保存配置失败");
        }
    }

    @GetMapping("/public")
    @Operation(summary = "获取公开配置（非敏感信息，供前端展示）")
    public RestResult<Map<String, String>> getPublicConfigs() {
        try {
            String[] publicKeys = {
                "default_llm_model",
                "default_prompt_template",
                "default_temperature",
                "default_top_p",
                "default_max_tokens",
                "default_top_k",
                "default_chunk_size",
                "default_embedding_model"
            };

            Map<String, String> result = new LinkedHashMap<>();
            for (String key : publicKeys) {
                String value = systemConfigService.getConfigValue("ragflow", key);
                if (value != null) {
                    result.put(key, value);
                }
            }
            return RestResult.success().data(result);
        } catch (Exception e) {
            log.error("获取公开配置失败", e);
            return RestResult.fail().message("获取公开配置失败");
        }
    }
}
