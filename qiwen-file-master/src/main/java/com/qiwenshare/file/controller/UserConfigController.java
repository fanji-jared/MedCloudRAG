package com.qiwenshare.file.controller;

import com.qiwenshare.common.result.RestResult;
import com.qiwenshare.common.util.security.JwtUser;
import com.qiwenshare.common.util.security.SessionUtil;
import com.qiwenshare.file.service.UserConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;

@Slf4j
@RestController
@RequestMapping("/api/chat")
@Tag(name = "user-config", description = "用户聊天配置接口")
public class UserConfigController {

    @Resource
    private UserConfigService userConfigService;

    @GetMapping("/user-config")
    @Operation(summary = "获取当前用户的聊天配置")
    public RestResult<Map<String, Object>> getUserConfig() {
        try {
            JwtUser jwtUser = SessionUtil.getSession();
            Long userId = Long.parseLong(jwtUser.getUserId());

            Map<String, String> userConfigs = userConfigService.getUserConfigs(userId);
            List<String> adjustableKeys = userConfigService.getAdjustableParamKeys();

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("canAdjustParams", true);
            result.put("adjustableParamKeys", adjustableKeys);
            result.put("userConfigs", userConfigs);

            log.info("获取用户聊天配置: userId={}, 配置数={}", userId, userConfigs.size());
            return RestResult.success().data(result);
        } catch (Exception e) {
            log.error("获取用户聊天配置失败", e);
            return RestResult.fail().message("获取用户聊天配置失败: " + e.getMessage());
        }
    }

    @PutMapping("/user-config")
    @Operation(summary = "更新用户聊天配置")
    public RestResult<Void> updateUserConfig(@RequestBody Map<String, String> configMap) {
        try {
            JwtUser jwtUser = SessionUtil.getSession();
            Long userId = Long.parseLong(jwtUser.getUserId());

            List<String> adjustableKeys = userConfigService.getAdjustableParamKeys();
            int updatedCount = 0;

            for (Map.Entry<String, String> entry : configMap.entrySet()) {
                String configKey = entry.getKey();
                String configValue = entry.getValue();

                if (!adjustableKeys.contains(configKey)) {
                    log.warn("尝试更新非允许的配置项: {}, userId={}", configKey, userId);
                    continue;
                }

                boolean success = userConfigService.saveUserConfig(userId, configKey, configValue);
                if (success) {
                    updatedCount++;
                    log.debug("更新用户配置成功: userId={}, key={}, value={}", userId, configKey, configValue);
                }
            }

            log.info("批量更新用户配置: userId={}, 更新数={}", userId, updatedCount);
            return RestResult.success().message("成功更新 " + updatedCount + " 项配置");
        } catch (Exception e) {
            log.error("更新用户聊天配置失败", e);
            return RestResult.fail().message("更新用户聊天配置失败: " + e.getMessage());
        }
    }

    @GetMapping("/merged-params")
    @Operation(summary = "获取合并后的参数（用于前端初始化）")
    public RestResult<Map<String, Object>> getMergedParams(
            @RequestParam(value = "kbId", required = false) String kbId) {
        try {
            JwtUser jwtUser = SessionUtil.getSession();
            Long userId = Long.parseLong(jwtUser.getUserId());

            Map<String, Object> mergedParams = userConfigService.getMergedChatParams(kbId, userId);

            List<String> adjustableKeys = userConfigService.getAdjustableParamKeys();

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("params", mergedParams);
            result.put("canAdjustParams", true);
            result.put("adjustableParamKeys", adjustableKeys);
            result.put("sourceInfo", buildSourceInfo(kbId));

            log.info("获取合并参数: userId={}, kbId={}, 参数数={}", userId, kbId, mergedParams.size());
            return RestResult.success().data(result);
        } catch (Exception e) {
            log.error("获取合并参数失败: kbId={}", kbId, e);
            return RestResult.fail().message("获取合并参数失败: " + e.getMessage());
        }
    }

    private Map<String, Object> buildSourceInfo(String kbId) {
        Map<String, Object> sourceInfo = new LinkedHashMap<>();
        sourceInfo.put("systemDefaults", true);
        sourceInfo.put("kbConfig", kbId != null && !kbId.isEmpty());
        sourceInfo.put("userConfig", true);
        sourceInfo.put("mergeOrder", Arrays.asList("system_defaults", "knowledge_base", "user_prefs"));
        return sourceInfo;
    }
}
