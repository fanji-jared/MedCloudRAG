package com.qiwenshare.file.controller;

import com.alibaba.fastjson2.JSONObject;
import com.qiwenshare.common.result.RestResult;
import com.qiwenshare.common.util.DateUtil;
import com.qiwenshare.file.api.IFileService;
import com.qiwenshare.file.api.IUserFileService;
import com.qiwenshare.file.client.RAGFlowApiClient;
import com.qiwenshare.file.domain.FileBean;
import com.qiwenshare.file.domain.FileMetadata;
import com.qiwenshare.file.domain.UserFile;
import com.qiwenshare.file.service.FileMetadataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/file")
@Tag(name = "fileMetadata", description = "文件元数据接口")
public class FileMetadataController {

    @Resource
    private FileMetadataService fileMetadataService;

    @Resource
    private IUserFileService userFileService;

    @Resource
    private IFileService fileService;

    @Resource
    private RAGFlowApiClient ragFlowApiClient;

    @GetMapping("/ai/supported-types")
    @Operation(summary = "获取支持AI功能的文件类型列表")
    public RestResult<Map<String, Object>> getSupportedAiTypes() {
        Map<String, Object> result = new HashMap<>();
        result.put("summarySupportedExtensions", ragFlowApiClient.getSummarySupportedExtensions());
        return RestResult.success().data(result);
    }

    @GetMapping("/metadata/{fileId}")
    @Operation(summary = "获取文件元数据")
    public RestResult<FileMetadata> getMetadata(@PathVariable String fileId) {
        FileMetadata metadata = fileMetadataService.getByUserFileId(fileId);
        if (metadata == null) {
            return RestResult.fail().message("文件元数据不存在");
        }
        return RestResult.success().data(metadata);
    }

    @PostMapping("/metadata")
    @Operation(summary = "创建或更新文件元数据")
    public RestResult<FileMetadata> saveMetadata(@RequestBody FileMetadata metadata) {
        FileMetadata existing = fileMetadataService.getByUserFileId(metadata.getUserFileId());
        
        if (existing == null) {
            metadata.setCreateTime(DateUtil.getCurrentTime());
            metadata.setUpdateTime(DateUtil.getCurrentTime());
            fileMetadataService.save(metadata);
        } else {
            metadata.setMetadataId(existing.getMetadataId());
            metadata.setUpdateTime(DateUtil.getCurrentTime());
            fileMetadataService.updateById(metadata);
        }
        
        return RestResult.success().data(metadata);
    }

    @GetMapping("/metadata/patient/{patientId}")
    @Operation(summary = "根据患者ID获取文件元数据列表")
    public RestResult<List<FileMetadata>> getMetadataByPatientId(@PathVariable String patientId) {
        List<FileMetadata> list = fileMetadataService.listByPatientId(patientId);
        return RestResult.success().data(list);
    }

    @GetMapping("/metadata/doctor/{doctorId}")
    @Operation(summary = "根据医生ID获取文件元数据列表")
    public RestResult<List<FileMetadata>> getMetadataByDoctorId(@PathVariable String doctorId) {
        List<FileMetadata> list = fileMetadataService.listByDoctorId(doctorId);
        return RestResult.success().data(list);
    }

    @PostMapping("/ai/summary")
    @Operation(summary = "生成文件摘要")
    public RestResult<Map<String, Object>> generateSummary(@RequestBody Map<String, Object> request) {
        String userFileId = (String) request.get("userFileId");
        Integer maxLength = (Integer) request.getOrDefault("maxLength", 500);
        
        if (userFileId == null) {
            return RestResult.fail().message("缺少userFileId参数");
        }
        
        UserFile userFile = userFileService.getById(userFileId);
        if (userFile == null) {
            return RestResult.fail().message("文件不存在");
        }
        
        String fileId = userFile.getFileId();
        FileBean fileBean = fileService.getById(fileId);
        if (fileBean == null || fileBean.getFileUrl() == null) {
            return RestResult.fail().message("文件URL不存在");
        }
        
        String fileUrl = fileBean.getFileUrl();
        String fileType = userFile.getExtendName();

        if (!ragFlowApiClient.isSummarySupported(fileType)) {
            return RestResult.fail().message("该文件类型不支持摘要生成");
        }

        String minioPath = fileUrl;
        if (fileUrl.startsWith("minio://")) {
            minioPath = fileUrl.replaceFirst("minio://[^/]+/", "");
        }
        if (minioPath.startsWith("files/")) {
            minioPath = minioPath.substring(6);
        }
        
        String summary = ragFlowApiClient.generateSummary(userFileId, minioPath, fileType, maxLength != null ? maxLength : 500);
        
        FileMetadata metadata = fileMetadataService.getByUserFileId(userFileId);
        if (metadata != null) {
            metadata.setFileSummary(summary);
            metadata.setUpdateTime(DateUtil.getCurrentTime());
            fileMetadataService.updateById(metadata);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("userFileId", userFileId);
        result.put("summary", summary);
        
        return RestResult.success().data(result);
    }

    @PostMapping("/ai/naming")
    @Operation(summary = "生成智能命名建议")
    public RestResult<Map<String, Object>> generateNaming(@RequestBody Map<String, Object> request) {
        String userFileId = (String) request.get("userFileId");
        String originalName = (String) request.get("originalName");
        
        if (userFileId == null && originalName == null) {
            return RestResult.fail().message("缺少userFileId或originalName参数");
        }
        
        if (userFileId != null && originalName == null) {
            UserFile userFile = userFileService.getById(userFileId);
            if (userFile == null) {
                return RestResult.fail().message("文件不存在");
            }
            originalName = userFile.getFileName();
            if (originalName != null && !originalName.contains(".") && userFile.getExtendName() != null) {
                originalName = originalName + "." + userFile.getExtendName();
            }
        }
        
        FileMetadata metadata = fileMetadataService.getByUserFileId(userFileId);
        Map<String, Object> metadataMap = new HashMap<>();
        String summary = null;
        boolean hasMetadata = false;
        
        if (metadata != null) {
            if (metadata.getPatientName() != null && !metadata.getPatientName().isEmpty()) {
                metadataMap.put("patient_name", metadata.getPatientName());
                hasMetadata = true;
            }
            if (metadata.getPatientId() != null && !metadata.getPatientId().isEmpty()) {
                metadataMap.put("patient_id", metadata.getPatientId());
                hasMetadata = true;
            }
            if (metadata.getDepartment() != null && !metadata.getDepartment().isEmpty()) {
                metadataMap.put("department", metadata.getDepartment());
                hasMetadata = true;
            }
            if (metadata.getDiagnosis() != null && !metadata.getDiagnosis().isEmpty()) {
                metadataMap.put("diagnosis_info", metadata.getDiagnosis());
                hasMetadata = true;
            }
            if (metadata.getFileCategory() != null && !metadata.getFileCategory().isEmpty()) {
                metadataMap.put("file_category", metadata.getFileCategory());
                hasMetadata = true;
            }
            if (metadata.getVisitDate() != null && !metadata.getVisitDate().isEmpty()) {
                metadataMap.put("visit_date", metadata.getVisitDate());
                hasMetadata = true;
            }
            summary = metadata.getFileSummary();
        }
        
        String fileType = "";
        if (originalName != null && originalName.contains(".")) {
            fileType = originalName.substring(originalName.lastIndexOf(".") + 1);
        }

        JSONObject namingResult;
        if (!hasMetadata && (summary == null || summary.isEmpty())) {
            namingResult = buildNamingFromOriginalName(originalName, metadata);
        } else {
            namingResult = ragFlowApiClient.generateNamingSuggestion(originalName, fileType, metadataMap, summary);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("userFileId", userFileId);
        
        if (namingResult != null) {
            result.put("suggestedName", namingResult.getString("suggested_name"));
            result.put("alternativeNames", namingResult.getJSONArray("alternative_names"));
            
            if (metadata != null && namingResult.getString("suggested_name") != null) {
                metadata.setSuggestedName(namingResult.getString("suggested_name"));
                metadata.setUpdateTime(DateUtil.getCurrentTime());
                fileMetadataService.updateById(metadata);
            }
        }
        
        return RestResult.success().data(result);
    }

    private JSONObject buildNamingFromOriginalName(String originalName, FileMetadata metadata) {
        JSONObject result = new JSONObject();
        String ext = "";
        String nameWithoutExt = originalName != null ? originalName : "未命名文件";
        if (originalName != null && originalName.contains(".")) {
            ext = "." + originalName.substring(originalName.lastIndexOf(".") + 1);
            nameWithoutExt = originalName.substring(0, originalName.lastIndexOf("."));
        }
        
        StringBuilder suggestedName = new StringBuilder(nameWithoutExt);
        if (metadata != null) {
            if (metadata.getPatientName() != null && !metadata.getPatientName().isEmpty()) {
                suggestedName.append("_").append(metadata.getPatientName());
            }
            if (metadata.getDepartment() != null && !metadata.getDepartment().isEmpty()) {
                suggestedName.append("_").append(metadata.getDepartment());
            }
            if (metadata.getVisitDate() != null && !metadata.getVisitDate().isEmpty()) {
                suggestedName.append("_").append(metadata.getVisitDate());
            }
        }
        suggestedName.append(ext);
        
        result.put("suggested_name", suggestedName.toString());
        
        java.util.List<String> alternatives = new java.util.ArrayList<>();
        alternatives.add(nameWithoutExt + "_文件" + ext);
        if (metadata != null && metadata.getFileCategory() != null && !metadata.getFileCategory().isEmpty()) {
            alternatives.add(nameWithoutExt + "_" + metadata.getFileCategory() + ext);
        }
        result.put("alternative_names", alternatives);
        
        return result;
    }

    @PostMapping("/ai/complete")
    @Operation(summary = "一键完成AI辅助功能（摘要+命名建议）")
    public RestResult<Map<String, Object>> completeAiAssist(@RequestBody Map<String, Object> request) {
        String userFileId = (String) request.get("userFileId");
        Integer maxLength = (Integer) request.getOrDefault("maxLength", 500);
        
        if (userFileId == null) {
            return RestResult.fail().message("缺少userFileId参数");
        }
        
        UserFile userFile = userFileService.getById(userFileId);
        if (userFile == null) {
            return RestResult.fail().message("文件不存在");
        }
        
        String fileId = userFile.getFileId();
        FileBean fileBean = fileService.getById(fileId);
        String fileUrl = fileBean != null ? fileBean.getFileUrl() : null;
        String originalName = userFile.getFileName();
        String fileType = userFile.getExtendName();
        
        String minioPath = fileUrl;
        if (fileUrl != null && fileUrl.startsWith("minio://")) {
            minioPath = fileUrl.replaceFirst("minio://[^/]+/", "");
        }
        
        String summary = null;
        if (fileUrl != null) {
            summary = ragFlowApiClient.generateSummary(userFileId, minioPath, fileType, maxLength != null ? maxLength : 500);
        }
        
        FileMetadata metadata = fileMetadataService.getByUserFileId(userFileId);
        Map<String, Object> metadataMap = new HashMap<>();
        
        if (metadata != null) {
            metadataMap.put("patient_name", metadata.getPatientName() != null ? metadata.getPatientName() : "");
            metadataMap.put("patient_id", metadata.getPatientId() != null ? metadata.getPatientId() : "");
            metadataMap.put("department", metadata.getDepartment() != null ? metadata.getDepartment() : "");
            metadataMap.put("diagnosis_info", metadata.getDiagnosis() != null ? metadata.getDiagnosis() : "");
            metadataMap.put("file_category", metadata.getFileCategory() != null ? metadata.getFileCategory() : "");
            metadataMap.put("visit_date", metadata.getVisitDate() != null ? metadata.getVisitDate() : "");
        }
        
        JSONObject namingResult = ragFlowApiClient.generateNamingSuggestion(originalName, fileType, metadataMap, summary);
        
        if (metadata != null) {
            if (summary != null) {
                metadata.setFileSummary(summary);
            }
            if (namingResult != null && namingResult.getString("suggested_name") != null) {
                metadata.setSuggestedName(namingResult.getString("suggested_name"));
            }
            metadata.setUpdateTime(DateUtil.getCurrentTime());
            fileMetadataService.updateById(metadata);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("userFileId", userFileId);
        result.put("summary", summary);
        if (namingResult != null) {
            result.put("suggestedName", namingResult.getString("suggested_name"));
            result.put("alternativeNames", namingResult.getJSONArray("alternative_names"));
        }
        
        return RestResult.success().data(result);
    }
}
