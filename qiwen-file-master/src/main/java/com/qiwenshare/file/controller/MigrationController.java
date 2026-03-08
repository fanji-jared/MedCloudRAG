package com.qiwenshare.file.controller;

import com.qiwenshare.common.util.RestResult;
import com.qiwenshare.common.util.RestResultUtils;
import com.qiwenshare.file.service.DataMigrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/admin/migration")
@Tag(name = "migration", description = "数据迁移管理")
public class MigrationController {

    @Resource
    private DataMigrationService dataMigrationService;

    @Operation(summary = "迁移历史文件", description = "将历史文件迁移到统一存储路径")
    @PostMapping("/files")
    @PreAuthorize("hasRole('admin')")
    public RestResult<Map<String, Object>> migrateFiles() {
        dataMigrationService.migrateHistoricalFiles();
        Map<String, Object> result = new HashMap<>();
        result.put("message", "迁移任务已执行完成");
        return RestResultUtils.success(result);
    }

    @Operation(summary = "获取迁移状态", description = "获取文件迁移状态")
    @GetMapping("/status")
    @PreAuthorize("hasRole('admin')")
    public RestResult<DataMigrationService.MigrationStatus> getMigrationStatus() {
        DataMigrationService.MigrationStatus status = dataMigrationService.getMigrationStatus();
        return RestResultUtils.success(status);
    }
}
