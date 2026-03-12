package com.qiwenshare.file.controller;

import com.alibaba.fastjson2.JSON;
import com.qiwenshare.common.result.RestResult;
import com.qiwenshare.file.domain.SystemConfig;
import com.qiwenshare.file.dto.watermark.WatermarkConfigDTO;
import com.qiwenshare.file.service.SystemConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@RestController
@RequestMapping("/api/admin/watermark")
@Tag(name = "watermark", description = "水印配置接口")
public class WatermarkConfigController {
    
    private static final String CONFIG_GROUP = "watermark";
    private static final String CONFIG_KEY = "config";
    
    @Resource
    private SystemConfigService systemConfigService;
    
    @Operation(summary = "获取水印配置", description = "获取当前水印配置")
    @GetMapping("/config")
    public RestResult<WatermarkConfigDTO> getWatermarkConfig() {
        WatermarkConfigDTO config = getWatermarkConfigFromDB();
        return RestResult.success().data(config);
    }
    
    @Operation(summary = "更新水印配置", description = "更新水印配置")
    @PutMapping("/config")
    public RestResult<Void> updateWatermarkConfig(@RequestBody WatermarkConfigDTO dto) {
        saveWatermarkConfig(dto);
        return RestResult.success();
    }
    
    @Operation(summary = "重置水印配置", description = "重置为默认配置")
    @PostMapping("/reset")
    public RestResult<WatermarkConfigDTO> resetWatermarkConfig() {
        WatermarkConfigDTO defaultConfig = new WatermarkConfigDTO();
        saveWatermarkConfig(defaultConfig);
        return RestResult.success().data(defaultConfig);
    }
    
    @Operation(summary = "获取水印配置（用户端）", description = "用户端获取水印配置")
    @GetMapping("/config/public")
    public RestResult<WatermarkConfigDTO> getPublicWatermarkConfig() {
        WatermarkConfigDTO config = getWatermarkConfigFromDB();
        return RestResult.success().data(config);
    }
    
    private WatermarkConfigDTO getWatermarkConfigFromDB() {
        String configValue = systemConfigService.getConfigValue(CONFIG_GROUP, CONFIG_KEY);
        if (configValue != null && !configValue.isEmpty()) {
            try {
                return JSON.parseObject(configValue, WatermarkConfigDTO.class);
            } catch (Exception e) {
                log.error("解析水印配置失败", e);
                return new WatermarkConfigDTO();
            }
        }
        return new WatermarkConfigDTO();
    }
    
    private void saveWatermarkConfig(WatermarkConfigDTO dto) {
        String jsonValue = JSON.toJSONString(dto);
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        
        SystemConfig config = systemConfigService.getConfigByGroupAndKey(CONFIG_GROUP, CONFIG_KEY);
        if (config == null) {
            config = new SystemConfig();
            config.setConfigGroup(CONFIG_GROUP);
            config.setConfigKey(CONFIG_KEY);
            config.setConfigDesc("水印配置");
            config.setCreateTime(now);
        }
        config.setConfigValue(jsonValue);
        config.setUpdateTime(now);
        
        systemConfigService.saveOrUpdateConfig(config);
    }
}
