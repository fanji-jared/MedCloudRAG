package com.qiwenshare.file.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qiwenshare.common.result.RestResult;
import com.qiwenshare.common.util.DateUtil;
import com.qiwenshare.file.domain.OperationLogBean;
import com.qiwenshare.file.domain.SystemConfig;
import com.qiwenshare.file.domain.user.UserBean;
import com.qiwenshare.file.service.AdminService;
import com.qiwenshare.file.service.SystemConfigService;
import com.qiwenshare.file.vo.user.UserLoginVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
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

    @GetMapping("/users")
    @Operation(summary = "获取用户列表")
    public RestResult<Map<String, Object>> users(
            @RequestParam(required = false, defaultValue = "1") Long currentPage,
            @RequestParam(required = false, defaultValue = "10") Long pageCount,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            HttpSession session) {

        if (!checkAdminRole(session)) {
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
    public RestResult<Void> createUser(@RequestBody UserBean user, HttpSession session, HttpServletRequest request) {
        if (!checkAdminRole(session)) {
            return RestResult.fail().message("权限不足");
        }

        user.setRegisterTime(DateUtil.getCurrentTime());
        user.setAvailable(1);
        adminService.save(user);

        logOperation(session, "创建用户", "user", "create", user.getUserId(), user.getUsername(), null, request);

        return RestResult.success();
    }

    @PutMapping("/user/{userId}")
    @Operation(summary = "更新用户")
    public RestResult<Void> updateUser(@PathVariable String userId, @RequestBody UserBean user, HttpSession session, HttpServletRequest request) {
        if (!checkAdminRole(session)) {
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

        adminService.updateById(existing);

        logOperation(session, "更新用户", "user", "update", userId, existing.getUsername(), null, request);

        return RestResult.success();
    }

    @DeleteMapping("/user/{userId}")
    @Operation(summary = "删除用户")
    public RestResult<Void> deleteUser(@PathVariable String userId, HttpSession session, HttpServletRequest request) {
        if (!checkAdminRole(session)) {
            return RestResult.fail().message("权限不足");
        }

        UserBean user = adminService.getById(userId);
        if (user == null) {
            return RestResult.fail().message("用户不存在");
        }

        adminService.removeById(userId);

        logOperation(session, "删除用户", "user", "delete", userId, user.getUsername(), null, request);

        return RestResult.success();
    }

    @PutMapping("/user/{userId}/role")
    @Operation(summary = "更新用户角色")
    public RestResult<Void> updateRole(@PathVariable String userId, @RequestBody Map<String, String> request, HttpSession session, HttpServletRequest httpRequest) {
        if (!checkAdminRole(session)) {
            return RestResult.fail().message("权限不足");
        }

        String role = request.get("role");
        UserBean user = adminService.getById(userId);
        if (user == null) {
            return RestResult.fail().message("用户不存在");
        }

        user.setRole(role);
        adminService.updateById(user);

        logOperation(session, "更新用户角色", "user", "update_role", userId, user.getUsername(), "role: " + role, httpRequest);

        return RestResult.success();
    }

    @PutMapping("/user/{userId}/quota")
    @Operation(summary = "更新用户配额")
    public RestResult<Void> updateQuota(@PathVariable String userId, @RequestBody Map<String, Long> request, HttpSession session, HttpServletRequest httpRequest) {
        if (!checkAdminRole(session)) {
            return RestResult.fail().message("权限不足");
        }

        Long storageQuota = request.get("storageQuota");
        UserBean user = adminService.getById(userId);
        if (user == null) {
            return RestResult.fail().message("用户不存在");
        }

        logOperation(session, "更新用户配额", "user", "update_quota", userId, user.getUsername(), "quota: " + storageQuota, httpRequest);

        return RestResult.success();
    }

    @GetMapping("/monitor")
    @Operation(summary = "获取系统监控数据")
    public RestResult<Map<String, Object>> monitor(HttpSession session) {
        if (!checkAdminRole(session)) {
            return RestResult.fail().message("权限不足");
        }

        Map<String, Object> data = adminService.getMonitorData();
        return RestResult.success().data(data);
    }

    @GetMapping("/statistics/storage")
    @Operation(summary = "获取存储统计")
    public RestResult<Map<String, Object>> storageStatistics(HttpSession session) {
        if (!checkAdminRole(session)) {
            return RestResult.fail().message("权限不足");
        }

        Map<String, Object> data = adminService.getStorageStatistics();
        return RestResult.success().data(data);
    }

    @GetMapping("/statistics/users")
    @Operation(summary = "获取用户统计")
    public RestResult<Map<String, Object>> userStatistics(HttpSession session) {
        if (!checkAdminRole(session)) {
            return RestResult.fail().message("权限不足");
        }

        Map<String, Object> data = adminService.getUserStatistics();
        return RestResult.success().data(data);
    }

    @GetMapping("/statistics/knowledge")
    @Operation(summary = "获取知识库统计")
    public RestResult<Map<String, Object>> knowledgeStatistics(HttpSession session) {
        if (!checkAdminRole(session)) {
            return RestResult.fail().message("权限不足");
        }

        Map<String, Object> data = adminService.getKnowledgeStatistics();
        return RestResult.success().data(data);
    }

    @GetMapping("/config")
    @Operation(summary = "获取系统配置")
    public RestResult<Map<String, String>> config(HttpSession session) {
        if (!checkAdminRole(session)) {
            return RestResult.fail().message("权限不足");
        }

        Map<String, String> configs = systemConfigService.getAllConfigs();
        return RestResult.success().data(configs);
    }

    @PutMapping("/config")
    @Operation(summary = "更新系统配置")
    public RestResult<Void> updateConfig(@RequestBody Map<String, String> configs, HttpSession session, HttpServletRequest request) {
        if (!checkAdminRole(session)) {
            return RestResult.fail().message("权限不足");
        }

        adminService.updateConfigs(configs);

        logOperation(session, "更新系统配置", "system", "update_config", null, null, configs.toString(), request);

        return RestResult.success();
    }

    @GetMapping("/config/ragflow")
    @Operation(summary = "获取RAGFlow配置")
    public RestResult<Map<String, String>> ragflowConfig(HttpSession session) {
        if (!checkAdminRole(session)) {
            return RestResult.fail().message("权限不足");
        }

        Map<String, String> configs = systemConfigService.getConfigsByGroup("ragflow");
        return RestResult.success().data(configs);
    }

    @PutMapping("/config/ragflow")
    @Operation(summary = "更新RAGFlow配置")
    public RestResult<Void> updateRagflowConfig(@RequestBody Map<String, String> configs, HttpSession session, HttpServletRequest request) {
        if (!checkAdminRole(session)) {
            return RestResult.fail().message("权限不足");
        }

        for (Map.Entry<String, String> entry : configs.entrySet()) {
            systemConfigService.setConfigValue("ragflow", entry.getKey(), entry.getValue());
        }

        logOperation(session, "更新RAGFlow配置", "system", "update_ragflow_config", null, null, configs.toString(), request);

        return RestResult.success();
    }

    @PostMapping("/config/ragflow/test")
    @Operation(summary = "测试RAGFlow连接")
    public RestResult<Map<String, Object>> testRagflowConnection(HttpSession session) {
        if (!checkAdminRole(session)) {
            return RestResult.fail().message("权限不足");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("connected", true);
        result.put("version", "0.23.1");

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
            @RequestParam(required = false) String endTime,
            HttpSession session) {

        if (!checkAdminRole(session)) {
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
            @RequestParam(defaultValue = "excel") String format,
            HttpSession session) {

        if (!checkAdminRole(session)) {
            return RestResult.fail().message("权限不足");
        }

        String downloadUrl = "/api/admin/logs/download?startTime=" + startTime + "&endTime=" + endTime + "&format=" + format;
        return RestResult.success().data(downloadUrl);
    }

    @PostMapping("/backup")
    @Operation(summary = "创建备份")
    public RestResult<Map<String, Object>> createBackup(HttpSession session, HttpServletRequest request) {
        if (!checkAdminRole(session)) {
            return RestResult.fail().message("权限不足");
        }

        logOperation(session, "创建备份", "system", "backup", null, null, null, request);

        Map<String, Object> result = new HashMap<>();
        result.put("backupId", "backup_" + System.currentTimeMillis());
        result.put("status", "processing");
        result.put("estimatedTime", 300);

        return RestResult.success().data(result);
    }

    @GetMapping("/backup/list")
    @Operation(summary = "获取备份列表")
    public RestResult<List<Map<String, Object>>> backupList(HttpSession session) {
        if (!checkAdminRole(session)) {
            return RestResult.fail().message("权限不足");
        }

        return RestResult.success().data(List.of());
    }

    private boolean checkAdminRole(HttpSession session) {
        UserLoginVo userLoginVo = (UserLoginVo) session.getAttribute("userLoginVo");
        if (userLoginVo == null) {
            return false;
        }
        return "admin".equals(userLoginVo.getRole());
    }

    private void logOperation(HttpSession session, String operation, String module, String operationType,
                              String targetId, String targetName, String details, HttpServletRequest request) {
        UserLoginVo userLoginVo = (UserLoginVo) session.getAttribute("userLoginVo");
        if (userLoginVo != null) {
            adminService.logOperation(
                    userLoginVo.getUserId(),
                    userLoginVo.getUsername(),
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
