package com.qiwenshare.file.controller;

import com.alibaba.fastjson.JSON;
import com.qiwenshare.file.common.RestResult;
import com.qiwenshare.file.domain.SystemConfig;
import com.qiwenshare.file.dto.watermark.WatermarkConfigDTO;
import com.qiwenshare.file.service.SystemConfigService;
import com.qiwenshare.file.annotation.OperationLog;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/admin/watermark")
@Api(tags = "watermark")
public class WatermarkConfigController {
    
    private static final String CONFIG_GROUP = "watermark";
    private static final String CONFIG_KEY = "config";
    
    @Resource
    private SystemConfigService systemConfigService;
    
    @ApiOperation(value = "获取水印配置", notes = "获取当前水印配置")
    @GetMapping("/config")
    public RestResult<WatermarkConfigDTO> getWatermarkConfig() {
        WatermarkConfigDTO config = getWatermarkConfigFromDB();
        return RestResult.success().data(config);
    }
    
    @ApiOperation(value = "更新水印配置", notes = "更新水印配置")
    @PutMapping("/config")
    @OperationLog(type = "WATERMARK_CONFIG", module = "系统管理", desc = "更新水印配置")
    public RestResult<Void> updateWatermarkConfig(@RequestBody WatermarkConfigDTO dto) {
        saveWatermarkConfig(dto);
        return RestResult.success();
    }
    
    @ApiOperation(value = "重置水印配置", notes = "重置为默认配置")
    @PostMapping("/reset")
    @OperationLog(type = "WATERMARK_CONFIG", module = "系统管理", desc = "重置水印配置")
    public RestResult<WatermarkConfigDTO> resetWatermarkConfig() {
        WatermarkConfigDTO defaultConfig = new WatermarkConfigDTO();
        saveWatermarkConfig(defaultConfig);
        return RestResult.success().data(defaultConfig);
    }
    
    @ApiOperation(value = "获取水印配置（用户端）", notes = "用户端获取水印配置")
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
        
        systemConfigService.saveOrUpdate(config);
    }
}
