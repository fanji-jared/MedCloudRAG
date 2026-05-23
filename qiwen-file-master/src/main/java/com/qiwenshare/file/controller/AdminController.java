package com.qiwenshare.file.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qiwenshare.common.result.RestResult;
import cn.hutool.core.util.IdUtil;
import com.qiwenshare.common.util.DateUtil;
import com.qiwenshare.common.util.HashUtils;
import com.qiwenshare.common.util.PasswordUtil;
import com.qiwenshare.common.util.security.JwtUser;
import com.qiwenshare.common.util.security.SessionUtil;
import com.qiwenshare.file.domain.OperationLogBean;
import com.qiwenshare.file.domain.StorageBean;
import com.qiwenshare.file.domain.SystemConfig;
import com.qiwenshare.file.domain.UpgradeRequest;
import com.qiwenshare.file.domain.user.UserBean;
import com.qiwenshare.file.mapper.StorageMapper;
import com.qiwenshare.file.mapper.UpgradeRequestMapper;
import com.qiwenshare.file.service.AdminService;
import com.qiwenshare.file.service.SystemConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/admin")
@Tag(name = "admin", description = "管理员接口")
public class AdminController {

    @Resource
    private AdminService adminService;

    @Resource
    private SystemConfigService systemConfigService;

    @Resource
    private com.qiwenshare.file.client.RAGFlowApiClient ragFlowApiClient;

    @Resource
    private UpgradeRequestMapper upgradeRequestMapper;

    @Resource
    private StorageMapper storageMapper;

    @GetMapping("/users")
    @Operation(summary = "获取用户列表")
    public RestResult<Map<String, Object>> users(
            @RequestParam(required = false, defaultValue = "1") Long currentPage,
            @RequestParam(required = false, defaultValue = "10") Long pageCount,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {

        if (!checkAdminRole()) {
            return RestResult.fail().message("权限不足");
        }

        Page<UserBean> page = adminService.listUsers(currentPage.intValue(), pageCount.intValue(), role, status, keyword);

        Map<String, Object> result = new HashMap<>();
        result.put("total", page.getTotal());
        result.put("list", page.getRecords());

        return RestResult.success().data(result);
    }

    @PostMapping("/user")
    @Operation(summary = "创建用户")
    public RestResult<Void> createUser(@RequestBody UserBean user, HttpServletRequest request) {
        if (!checkAdminRole()) {
            return RestResult.fail().message("权限不足");
        }

        user.setRegisterTime(DateUtil.getCurrentTime());
        user.setAvailable(1);
        user.setUserId(IdUtil.getSnowflakeNextIdStr());
        String salt = PasswordUtil.getSaltValue();
        user.setSalt(salt);
        user.setPassword(HashUtils.hashHex("MD5", user.getPassword(), salt, 1024));
        adminService.save(user);

        logOperation("创建用户", "user", "create", user.getUserId(), user.getUsername(), null, request);

        return RestResult.success();
    }

    @PutMapping("/user/{userId}")
    @Operation(summary = "更新用户")
    public RestResult<Void> updateUser(@PathVariable String userId, @RequestBody UserBean user, HttpServletRequest request) {
        if (!checkAdminRole()) {
            return RestResult.fail().message("权限不足");
        }

        UserBean existing = adminService.getById(userId);
        if (existing == null) {
            return RestResult.fail().message("用户不存在");
        }

        if (user.getRealName() != null) {
            existing.setRealName(user.getRealName());
        }
        if (user.getEmail() != null) {
            existing.setEmail(user.getEmail());
        }
        if (user.getTelephone() != null) {
            existing.setTelephone(user.getTelephone());
        }
        if (user.getDepartment() != null) {
            existing.setDepartment(user.getDepartment());
        }
        if (user.getHospital() != null) {
            existing.setHospital(user.getHospital());
        }
        if (user.getAvailable() != null) {
            existing.setAvailable(user.getAvailable());
        }

        adminService.updateById(existing);

        logOperation("更新用户", "user", "update", userId, existing.getUsername(), null, request);

        return RestResult.success();
    }

    @DeleteMapping("/user/{userId}")
    @Operation(summary = "删除用户")
    public RestResult<Void> deleteUser(@PathVariable String userId, HttpServletRequest request) {
        if (!checkAdminRole()) {
            return RestResult.fail().message("权限不足");
        }

        UserBean user = adminService.getById(userId);
        if (user == null) {
            return RestResult.fail().message("用户不存在");
        }

        adminService.removeById(userId);

        logOperation("删除用户", "user", "delete", userId, user.getUsername(), null, request);

        return RestResult.success();
    }

    @PutMapping("/user/{userId}/role")
    @Operation(summary = "更新用户角色")
    public RestResult<Void> updateUserRole(
            @PathVariable String userId,
            @RequestBody Map<String, String> request,
            HttpServletRequest httpRequest) {
        if (!checkAdminRole()) {
            return RestResult.fail().message("权限不足");
        }

        String role = request.get("role");
        UserBean user = adminService.getById(userId);
        if (user == null) {
            return RestResult.fail().message("用户不存在");
        }

        user.setRole(role);
        adminService.updateById(user);

        logOperation("更新用户角色", "user", "update_role", userId, user.getUsername(), "role: " + role, httpRequest);

        return RestResult.success();
    }

    @PutMapping("/user/{userId}/quota")
    @Operation(summary = "更新用户配额")
    public RestResult<Void> updateUserQuota(
            @PathVariable String userId,
            @RequestBody Map<String, Object> request,
            HttpServletRequest httpRequest) {
        if (!checkAdminRole()) {
            return RestResult.fail().message("权限不足");
        }

        UserBean user = adminService.getById(userId);
        if (user == null) {
            return RestResult.fail().message("用户不存在");
        }

        try {
            Long totalQuota = request.get("totalQuota") != null ?
                    Long.parseLong(request.get("totalQuota").toString()) : null;
            adminService.updateUserQuota(userId, totalQuota);
            logOperation("更新用户配额", "user", "update_quota", userId, user.getUsername(), request.toString(), httpRequest);
            return RestResult.success();
        } catch (Exception e) {
            log.error("更新用户配额失败", e);
            return RestResult.fail().message("更新配额失败: " + e.getMessage());
        }
    }

    @GetMapping("/monitor")
    @Operation(summary = "获取系统监控数据")
    public RestResult<Map<String, Object>> monitor() {
        if (!checkAdminRole()) {
            return RestResult.fail().message("权限不足");
        }

        Map<String, Object> data = adminService.getMonitorData();
        return RestResult.success().data(data);
    }

    @GetMapping("/statistics/storage")
    @Operation(summary = "获取存储统计")
    public RestResult<Map<String, Object>> storageStatistics() {
        if (!checkAdminRole()) {
            return RestResult.fail().message("权限不足");
        }

        Map<String, Object> data = adminService.getStorageStatistics();
        return RestResult.success().data(data);
    }

    @GetMapping("/statistics/users")
    @Operation(summary = "获取用户统计")
    public RestResult<Map<String, Object>> userStatistics() {
        if (!checkAdminRole()) {
            return RestResult.fail().message("权限不足");
        }

        Map<String, Object> data = adminService.getUserStatistics();
        return RestResult.success().data(data);
    }

    @GetMapping("/statistics/knowledge")
    @Operation(summary = "获取知识库统计")
    public RestResult<Map<String, Object>> knowledgeStatistics() {
        if (!checkAdminRole()) {
            return RestResult.fail().message("权限不足");
        }

        Map<String, Object> data = adminService.getKnowledgeStatistics();
        return RestResult.success().data(data);
    }

    @GetMapping("/config")
    @Operation(summary = "获取系统配置")
    public RestResult<Map<String, String>> config() {
        if (!checkAdminRole()) {
            return RestResult.fail().message("权限不足");
        }

        Map<String, String> configs = systemConfigService.getAllConfigs();
        return RestResult.success().data(configs);
    }

    @PutMapping("/config")
    @Operation(summary = "更新系统配置")
    public RestResult<Void> updateConfig(@RequestBody Map<String, String> configs, HttpServletRequest request) {
        if (!checkAdminRole()) {
            return RestResult.fail().message("权限不足");
        }

        adminService.updateConfigs(configs);

        logOperation("更新系统配置", "system", "update_config", null, null, configs.toString(), request);

        return RestResult.success();
    }

    @GetMapping("/config/ragflow")
    @Operation(summary = "获取RAGFlow配置")
    public RestResult<Map<String, String>> ragflowConfig() {
        if (!checkAdminRole()) {
            return RestResult.fail().message("权限不足");
        }

        Map<String, String> configs = systemConfigService.getConfigsByGroup("ragflow");
        if (configs == null) {
            configs = new HashMap<>();
        }
        return RestResult.success().data(configs);
    }

    @PutMapping("/config/ragflow")
    @Operation(summary = "更新RAGFlow配置")
    public RestResult<Void> updateRagflowConfig(@RequestBody Map<String, String> configs, HttpServletRequest request) {
        if (!checkAdminRole()) {
            return RestResult.fail().message("权限不足");
        }

        for (Map.Entry<String, String> entry : configs.entrySet()) {
            systemConfigService.setConfigValue("ragflow", entry.getKey(), entry.getValue());
        }

        logOperation("更新RAGFlow配置", "system", "update_ragflow_config", null, null, configs.toString(), request);

        return RestResult.success();
    }

    @PostMapping("/config/ragflow/test")
    @Operation(summary = "测试RAGFlow连接")
    public RestResult<Map<String, Object>> testRagflowConnection() {
        if (!checkAdminRole()) {
            return RestResult.fail().message("权限不足");
        }

        Map<String, Object> result = ragFlowApiClient.testRagflowConnection();
        return RestResult.success().data(result);
    }

    @GetMapping("/logs")
    @Operation(summary = "获取操作日志")
    public RestResult<Map<String, Object>> logs(
            @RequestParam(required = false, defaultValue = "1") Long currentPage,
            @RequestParam(required = false, defaultValue = "10") Long pageCount,
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) String operationType,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {

        if (!checkAdminRole()) {
            return RestResult.fail().message("权限不足");
        }

        Page<OperationLogBean> page = adminService.listLogs(currentPage.intValue(), pageCount.intValue(), userId, operationType, startTime, endTime);

        Map<String, Object> result = new HashMap<>();
        result.put("total", page.getTotal());
        result.put("list", page.getRecords());

        return RestResult.success().data(result);
    }

    @GetMapping("/logs/export")
    @Operation(summary = "导出操作日志")
    public RestResult<String> exportLogs(
            @RequestParam String startTime,
            @RequestParam String endTime,
            @RequestParam(defaultValue = "excel") String format) {

        if (!checkAdminRole()) {
            return RestResult.fail().message("权限不足");
        }

        String downloadUrl = "/api/admin/logs/download?startTime=" + startTime + "&endTime=" + endTime + "&format=" + format;
        return RestResult.success().data(downloadUrl);
    }

    @PostMapping("/backup")
    @Operation(summary = "创建备份")
    public RestResult<Map<String, Object>> createBackup(HttpServletRequest request) {
        if (!checkAdminRole()) {
            return RestResult.fail().message("权限不足");
        }

        logOperation("创建备份", "system", "backup", null, null, null, request);

        try {
            Map<String, Object> result = adminService.createDatabaseBackup();
            return RestResult.success().data(result);
        } catch (Exception e) {
            log.error("创建备份失败", e);
            return RestResult.fail().message("创建备份失败: " + e.getMessage());
        }
    }

    @GetMapping("/backup/status/{backupId}")
    @Operation(summary = "查询备份状态")
    public RestResult<Map<String, Object>> backupStatus(@PathVariable String backupId) {
        if (!checkAdminRole()) {
            return RestResult.fail().message("权限不足");
        }

        try {
            Map<String, Object> status = adminService.getBackupStatus(backupId);
            return RestResult.success().data(status);
        } catch (Exception e) {
            log.error("查询备份状态失败", e);
            return RestResult.fail().message("查询备份状态失败: " + e.getMessage());
        }
    }

    @GetMapping("/backup/list")
    @Operation(summary = "获取备份列表")
    public RestResult<List<Map<String, Object>>> backupList() {
        if (!checkAdminRole()) {
            return RestResult.fail().message("权限不足");
        }

        try {
            List<Map<String, Object>> list = adminService.listBackups();
            return RestResult.success().data(list);
        } catch (Exception e) {
            log.error("获取备份列表失败", e);
            return RestResult.fail().message("获取备份列表失败: " + e.getMessage());
        }
    }

    @GetMapping("/backup/download/{filename}")
    @Operation(summary = "下载备份文件")
    public ResponseEntity<org.springframework.core.io.Resource> downloadBackup(@PathVariable String filename, HttpServletRequest request) {
        if (!checkAdminRole()) {
            return ResponseEntity.status(403).build();
        }

        try {
            String backupDir = System.getProperty("user.home") + File.separator + "medcloud-backups";
            File backupFile = new File(backupDir, filename);

            if (!backupFile.exists() || !backupFile.isFile()) {
                return ResponseEntity.notFound().build();
            }

            String canonicalBackupDir = new File(backupDir).getCanonicalPath();
            String canonicalFilePath = backupFile.getCanonicalPath();
            if (!canonicalFilePath.startsWith(canonicalBackupDir)) {
                return ResponseEntity.status(403).build();
            }

            // Allow both .sql and .zip backup files
            if (!filename.endsWith(".sql") && !filename.endsWith(".zip")) {
                return ResponseEntity.status(400).build();
            }

            org.springframework.core.io.FileSystemResource resource = new org.springframework.core.io.FileSystemResource(backupFile);
            String encodedFilename = java.net.URLEncoder.encode(filename, "UTF-8").replaceAll("\\+", "%20");

            return ResponseEntity.ok()
                    .contentType(org.springframework.http.MediaType.APPLICATION_OCTET_STREAM)
                    .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + encodedFilename + "\"; filename*=UTF-8''" + encodedFilename)
                    .contentLength(backupFile.length())
                    .body(resource);
        } catch (Exception e) {
            log.error("下载备份文件失败: {}", filename, e);
            return ResponseEntity.status(500).build();
        }
    }

    private boolean checkAdminRole() {
        JwtUser jwtUser = SessionUtil.getSession();
        if (jwtUser == null) {
            return false;
        }
        UserBean user = adminService.getById(jwtUser.getUserId());
        if (user == null) {
            return false;
        }
        return "admin".equals(user.getRole());
    }

    @GetMapping("/upgrade-requests/pending-count")
    @Operation(summary = "获取待审核升级申请数量")
    public RestResult<Map<String, Object>> getPendingUpgradeCount() {
        if (!checkAdminRole()) {
            return RestResult.fail().message("权限不足");
        }

        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<UpgradeRequest> wrapper =
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        wrapper.eq(UpgradeRequest::getStatus, "pending");
        Long count = upgradeRequestMapper.selectCount(wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("count", count);
        return RestResult.success().data(result);
    }

    @GetMapping("/upgrade-requests")
    @Operation(summary = "获取升级申请列表")
    public RestResult<Map<String, Object>> listUpgradeRequests(
            @RequestParam(required = false, defaultValue = "pending") String status) {
        if (!checkAdminRole()) {
            return RestResult.fail().message("权限不足");
        }

        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<UpgradeRequest> wrapper =
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(status)) {
            wrapper.eq(UpgradeRequest::getStatus, status);
        }
        wrapper.orderByDesc(UpgradeRequest::getRequestTime);
        List<UpgradeRequest> requests = upgradeRequestMapper.selectList(wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("total", requests.size());
        result.put("list", requests);

        return RestResult.success().data(result);
    }

    @PutMapping("/upgrade-request/{id}/approve")
    @Operation(summary = "批准升级申请")
    public RestResult<Void> approveUpgradeRequest(@PathVariable Long id, HttpServletRequest request) {
        if (!checkAdminRole()) {
            return RestResult.fail().message("权限不足");
        }

        UpgradeRequest upgradeRequest = upgradeRequestMapper.selectById(id);
        if (upgradeRequest == null) {
            return RestResult.fail().message("申请不存在");
        }
        if (!"pending".equals(upgradeRequest.getStatus())) {
            return RestResult.fail().message("该申请已被处理");
        }

        upgradeRequest.setStatus("approved");
        upgradeRequest.setProcessTime(DateUtil.getCurrentTime());
        upgradeRequestMapper.updateById(upgradeRequest);

        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<StorageBean> storageWrapper =
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        storageWrapper.eq(StorageBean::getUserId, upgradeRequest.getUserId());
        StorageBean storageBean = storageMapper.selectOne(storageWrapper);
        if (storageBean != null) {
            storageBean.setTotalStorageSize(upgradeRequest.getTargetSizeGB().longValue() * 1024);
            storageMapper.updateById(storageBean);
        }

        logOperation("批准升级申请", "system", "approve_upgrade", String.valueOf(id), upgradeRequest.getUserId(), null, request);

        return RestResult.success();
    }

    @PutMapping("/upgrade-request/{id}/reject")
    @Operation(summary = "拒绝升级申请")
    public RestResult<Void> rejectUpgradeRequest(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body,
            HttpServletRequest request) {
        if (!checkAdminRole()) {
            return RestResult.fail().message("权限不足");
        }

        UpgradeRequest upgradeRequest = upgradeRequestMapper.selectById(id);
        if (upgradeRequest == null) {
            return RestResult.fail().message("申请不存在");
        }
        if (!"pending".equals(upgradeRequest.getStatus())) {
            return RestResult.fail().message("该申请已被处理");
        }

        upgradeRequest.setStatus("rejected");
        upgradeRequest.setProcessTime(DateUtil.getCurrentTime());
        if (body != null && body.containsKey("remark")) {
            upgradeRequest.setProcessRemark(body.get("remark"));
        }
        upgradeRequestMapper.updateById(upgradeRequest);

        logOperation("拒绝升级申请", "system", "reject_upgrade", String.valueOf(id), upgradeRequest.getUserId(), null, request);

        return RestResult.success();
    }

    @PutMapping("/config/registration")
    @Operation(summary = "开关用户注册")
    public RestResult<Void> toggleRegistration(@RequestBody Map<String, Boolean> body, HttpServletRequest request) {
        if (!checkAdminRole()) {
            return RestResult.fail().message("权限不足");
        }

        Boolean open = body.get("open");
        if (open == null) {
            return RestResult.fail().message("参数错误");
        }

        systemConfigService.setConfigValue("system", "registration_open", open ? "true" : "false");

        logOperation("切换注册开关", "system", "toggle_registration", null, null, "open: " + open, request);

        return RestResult.success();
    }

    private void logOperation(String operation, String module, String operationType,
                              String targetId, String targetName, String details, HttpServletRequest request) {
        JwtUser jwtUser = SessionUtil.getSession();
        if (jwtUser != null) {
            adminService.logOperation(
                    jwtUser.getUserId(),
                    jwtUser.getUsername(),
                    operation,
                    operationType,
                    module,
                    targetId,
                    targetName,
                    details,
                    "success",
                    getClientIp(request),
                    request.getHeader("User-Agent"),
                    0,
                    null
            );
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
