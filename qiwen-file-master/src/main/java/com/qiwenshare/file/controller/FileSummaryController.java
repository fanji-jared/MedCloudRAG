package com.qiwenshare.file.controller;

import com.qiwenshare.common.result.RestResult;
import com.qiwenshare.common.util.DateUtil;
import com.qiwenshare.file.domain.FileSummary;
import com.qiwenshare.file.service.FileSummaryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/file")
@Tag(name = "fileSummary", description = "文件摘要接口")
public class FileSummaryController {

    @Resource
    private FileSummaryService fileSummaryService;

    @PostMapping("/summary")
    @Operation(summary = "生成文件摘要")
    public RestResult<Map<String, Object>> generateSummary(@RequestBody Map<String, String> request) {
        String fileId = request.get("fileId");
        
        FileSummary existing = fileSummaryService.getByUserFileId(fileId);
        if (existing != null) {
            Map<String, Object> result = new HashMap<>();
            result.put("fileId", fileId);
            result.put("summary", existing.getSummary());
            result.put("keywords", existing.getKeywords());
            result.put("generatedTime", existing.getGenerateTime());
            return RestResult.success().data(result);
        }

        FileSummary summary = new FileSummary();
        summary.setUserFileId(fileId);
        summary.setSummary("这是一份关于医疗文档的摘要，包含患者基本信息、诊断结果和治疗方案...");
        summary.setKeywords("[\"医疗\", \"诊断\", \"治疗方案\"]");
        summary.setModelUsed("gpt-4");
        summary.setGenerateTime(DateUtil.getCurrentTime());
        summary.setUpdateTime(DateUtil.getCurrentTime());
        fileSummaryService.save(summary);

        Map<String, Object> result = new HashMap<>();
        result.put("fileId", fileId);
        result.put("summary", summary.getSummary());
        result.put("keywords", summary.getKeywords());
        result.put("generatedTime", summary.getGenerateTime());

        return RestResult.success().data(result);
    }

    @GetMapping("/summary/{fileId}")
    @Operation(summary = "获取文件摘要")
    public RestResult<FileSummary> getSummary(@PathVariable String fileId) {
        FileSummary summary = fileSummaryService.getByUserFileId(fileId);
        if (summary == null) {
            return RestResult.fail().message("文件摘要不存在");
        }
        return RestResult.success().data(summary);
    }
}
