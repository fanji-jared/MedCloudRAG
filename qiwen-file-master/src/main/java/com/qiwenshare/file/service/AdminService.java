package com.qiwenshare.file.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qiwenshare.common.util.DateUtil;
import com.qiwenshare.file.domain.OperationLogBean;
import com.qiwenshare.file.domain.SystemConfig;
import com.qiwenshare.file.domain.user.UserBean;
import com.qiwenshare.file.mapper.OperationLogMapper;
import com.qiwenshare.file.mapper.SystemConfigMapper;
import com.qiwenshare.file.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;
import java.util.*;

@Slf4j
@Service
public class AdminService extends ServiceImpl<UserMapper, UserBean> {

    @Resource
    private OperationLogMapper operationLogMapper;

    @Resource
    private SystemConfigMapper systemConfigMapper;

    @Resource
    private SystemConfigService systemConfigService;

    public Page<UserBean> listUsers(Integer currentPage, Integer pageCount, String role, String status, String keyword) {
        Page<UserBean> page = new Page<>(currentPage, pageCount);
        LambdaQueryWrapper<UserBean> wrapper = new LambdaQueryWrapper<>();

        if (role != null && !role.isEmpty()) {
            wrapper.eq(UserBean::getRole, role);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(UserBean::getStatus, status);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(UserBean::getUsername, keyword)
                    .or()
                    .like(UserBean::getEmail, keyword));
        }

        return page(page, wrapper);
    }

    public void logOperation(String userId, String username, String operation, String operationType,
                             String module, String targetId, String targetName, String details,
                             String status, String ipAddress, String userAgent, Integer duration, String errorMessage) {
        OperationLogBean log = new OperationLogBean();
        log.setUserId(userId);
        log.setOperation(operation);
        log.setTargetName(targetName);
        log.setIpAddress(ipAddress);
        log.setStatus(status);
        log.setDetails(details);
        log.setCreateTime(DateUtil.getCurrentTime());
        log.setUserAgent(userAgent);
        log.setDuration(duration);
        log.setErrorMessage(errorMessage);
        operationLogMapper.insert(log);
    }

    public Page<OperationLogBean> listLogs(Integer currentPage, Integer pageCount, String userId,
                                        String operationType, String startTime, String endTime) {
        Page<OperationLogBean> page = new Page<>(currentPage, pageCount);
        LambdaQueryWrapper<OperationLogBean> wrapper = new LambdaQueryWrapper<>();

        if (userId != null && !userId.isEmpty()) {
            wrapper.eq(OperationLogBean::getUserId, userId);
        }
        if (operationType != null && !operationType.isEmpty()) {
            wrapper.eq(OperationLogBean::getOperationType, operationType);
        }
        if (startTime != null && !startTime.isEmpty()) {
            wrapper.ge(OperationLogBean::getCreateTime, startTime);
        }
        if (endTime != null && !endTime.isEmpty()) {
            wrapper.le(OperationLogBean::getCreateTime, endTime);
        }

        wrapper.orderByDesc(OperationLogBean::getCreateTime);
        return operationLogMapper.selectPage(page, wrapper);
    }

    public Map<String, Object> getMonitorData() {
        Map<String, Object> data = new HashMap<>();

        OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
        Runtime runtime = Runtime.getRuntime();

        Map<String, Object> cpu = new HashMap<>();
        cpu.put("usage", osBean.getSystemLoadAverage());
        cpu.put("cores", osBean.getAvailableProcessors());
        data.put("cpu", cpu);

        Map<String, Object> memory = new HashMap<>();
        long totalMemory = runtime.totalMemory();
        long freeMemory = runtime.freeMemory();
        long usedMemory = totalMemory - freeMemory;
        memory.put("total", totalMemory);
        memory.put("used", usedMemory);
        memory.put("usage", (double) usedMemory / totalMemory * 100);
        data.put("memory", memory);

        List<Map<String, Object>> services = new ArrayList<>();
        
        Map<String, Object> mysql = new HashMap<>();
        mysql.put("name", "MySQL");
        mysql.put("status", "running");
        mysql.put("port", 5455);
        services.add(mysql);

        Map<String, Object> redis = new HashMap<>();
        redis.put("name", "Redis");
        redis.put("status", "running");
        redis.put("port", 6379);
        services.add(redis);

        Map<String, Object> minio = new HashMap<>();
        minio.put("name", "MinIO");
        minio.put("status", "running");
        minio.put("port", 9000);
        services.add(minio);

        Map<String, Object> ragflow = new HashMap<>();
        ragflow.put("name", "RAGFlow");
        ragflow.put("status", "running");
        ragflow.put("port", 9380);
        services.add(ragflow);

        data.put("services", services);

        return data;
    }

    public Map<String, Object> getStorageStatistics() {
        Map<String, Object> data = new HashMap<>();
        
        data.put("totalStorage", 1073741824000L);
        data.put("usedStorage", 536870912000L);
        data.put("fileCount", 10000);
        
        List<Map<String, Object>> byType = new ArrayList<>();
        Map<String, Object> pdf = new HashMap<>();
        pdf.put("type", "pdf");
        pdf.put("count", 3000);
        pdf.put("size", 322122547200L);
        byType.add(pdf);
        
        Map<String, Object> docx = new HashMap<>();
        docx.put("type", "docx");
        docx.put("count", 2000);
        docx.put("size", 107374182400L);
        byType.add(docx);
        data.put("byType", byType);

        return data;
    }

    public Map<String, Object> getUserStatistics() {
        Map<String, Object> data = new HashMap<>();
        
        long total = count();
        data.put("total", total);
        data.put("active", (long) count(new LambdaQueryWrapper<UserBean>().eq(UserBean::getStatus, "active")));
        data.put("inactive", (long) count(new LambdaQueryWrapper<UserBean>().eq(UserBean::getStatus, "inactive")));

        List<Map<String, Object>> byRole = new ArrayList<>();
        
        Map<String, Object> admin = new HashMap<>();
        admin.put("role", "admin");
        admin.put("count", count(new LambdaQueryWrapper<UserBean>().eq(UserBean::getRole, "admin")));
        byRole.add(admin);

        Map<String, Object> doctor = new HashMap<>();
        doctor.put("role", "doctor");
        doctor.put("count", count(new LambdaQueryWrapper<UserBean>().eq(UserBean::getRole, "doctor")));
        byRole.add(doctor);

        Map<String, Object> patient = new HashMap<>();
        patient.put("role", "patient");
        patient.put("count", count(new LambdaQueryWrapper<UserBean>().eq(UserBean::getRole, "patient")));
        byRole.add(patient);

        data.put("byRole", byRole);

        return data;
    }

    public Map<String, Object> getKnowledgeStatistics() {
        Map<String, Object> data = new HashMap<>();
        data.put("total", 50);
        data.put("totalFiles", 5000);
        data.put("totalChunks", 100000);

        List<Map<String, Object>> byStatus = new ArrayList<>();
        
        Map<String, Object> ready = new HashMap<>();
        ready.put("status", "ready");
        ready.put("count", 40);
        byStatus.add(ready);

        Map<String, Object> processing = new HashMap<>();
        processing.put("status", "processing");
        processing.put("count", 5);
        byStatus.add(processing);

        Map<String, Object> failed = new HashMap<>();
        failed.put("status", "failed");
        failed.put("count", 5);
        byStatus.add(failed);

        data.put("byStatus", byStatus);

        return data;
    }

    public void updateConfigs(Map<String, String> configs) {
        for (Map.Entry<String, String> entry : configs.entrySet()) {
            String[] keys = entry.getKey().split("\\.", 2);
            if (keys.length == 2) {
                SystemConfig config = new SystemConfig();
                config.setConfigGroup(keys[0]);
                config.setConfigKey(keys[1]);
                config.setConfigValue(entry.getValue());
                config.setCreateTime(DateUtil.getCurrentTime());
                config.setUpdateTime(DateUtil.getCurrentTime());
                systemConfigMapper.insertOrUpdate(config);
            }
        }
    }
}
