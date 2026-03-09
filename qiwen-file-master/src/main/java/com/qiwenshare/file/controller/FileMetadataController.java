package com.qiwenshare.file.controller;

import com.qiwenshare.common.result.RestResult;
import com.qiwenshare.common.util.DateUtil;
import com.qiwenshare.file.domain.FileMetadata;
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
}
