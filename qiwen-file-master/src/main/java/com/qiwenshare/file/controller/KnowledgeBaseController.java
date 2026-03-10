package com.qiwenshare.file.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qiwenshare.common.result.RestResult;
import com.qiwenshare.file.domain.KbFileAssociation;
import com.qiwenshare.file.domain.KnowledgeBase;
import com.qiwenshare.file.service.KnowledgeBaseService;
import com.qiwenshare.file.vo.user.UserLoginVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/knowledge")
@Tag(name = "knowledge", description = "知识库管理接口")
public class KnowledgeBaseController {

    @Resource
    private KnowledgeBaseService knowledgeBaseService;

    @GetMapping("/list")
    @Operation(summary = "获取知识库列表")
    public RestResult<Map<String, Object>> list(
            @RequestParam(required = false, defaultValue = "1") Long currentPage,
            @RequestParam(required = false, defaultValue = "10") Long pageCount,
            @RequestParam(required = false) String keyword,
            HttpSession session) {

        if (currentPage == null) currentPage = 1L;
        if (pageCount == null) pageCount = 10L;

        UserLoginVo userLoginVo = (UserLoginVo) session.getAttribute("userLoginVo");
        if (userLoginVo == null) {
            return RestResult.fail().message("用户未登录");
        }

        String userId = userLoginVo.getUserId();
        List<KnowledgeBase> list = knowledgeBaseService.listByUserId(userId);

        if (keyword != null && !keyword.isEmpty()) {
            list = list.stream()
                    .filter(kb -> kb.getName().contains(keyword) || 
                            (kb.getDescription() != null && kb.getDescription().contains(keyword)))
                    .collect(java.util.stream.Collectors.toList());
        }

        int total = list.size();
        int start = (currentPage.intValue() - 1) * pageCount.intValue();
        int end = Math.min(start + pageCount.intValue(), total);
        List<KnowledgeBase> pageList = list.subList(start, end);

        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("list", pageList);

        return RestResult.success().data(result);
    }

    @GetMapping("/{kbId}")
    @Operation(summary = "获取知识库详情")
    public RestResult<KnowledgeBase> detail(@PathVariable String kbId) {
        KnowledgeBase kb = knowledgeBaseService.getById(kbId);
        if (kb == null) {
            return RestResult.fail().message("知识库不存在");
        }
        return RestResult.success().data(kb);
    }

    @PostMapping("/create")
    @Operation(summary = "创建知识库")
    public RestResult<KnowledgeBase> create(@RequestBody KnowledgeBase kb, HttpSession session) {
        UserLoginVo userLoginVo = (UserLoginVo) session.getAttribute("userLoginVo");
        if (userLoginVo == null) {
            return RestResult.fail().message("用户未登录");
        }

        kb.setOwnerId(userLoginVo.getUserId());
        KnowledgeBase created = knowledgeBaseService.createKnowledgeBase(kb);
        return RestResult.success().data(created);
    }

    @PutMapping("/{kbId}")
    @Operation(summary = "更新知识库")
    public RestResult<Void> update(@PathVariable String kbId, @RequestBody KnowledgeBase kb) {
        KnowledgeBase existing = knowledgeBaseService.getById(kbId);
        if (existing == null) {
            return RestResult.fail().message("知识库不存在");
        }

        if (kb.getName() != null) {
            existing.setName(kb.getName());
        }
        if (kb.getDescription() != null) {
            existing.setDescription(kb.getDescription());
        }
        if (kb.getVisibility() != null) {
            existing.setVisibility(kb.getVisibility());
        }

        knowledgeBaseService.updateById(existing);
        return RestResult.success();
    }

    @DeleteMapping("/{kbId}")
    @Operation(summary = "删除知识库")
    public RestResult<Void> delete(@PathVariable String kbId) {
        knowledgeBaseService.deleteKnowledgeBase(kbId);
        return RestResult.success();
    }

    @GetMapping("/{kbId}/files")
    @Operation(summary = "获取知识库文件列表")
    public RestResult<Map<String, Object>> getFiles(
            @PathVariable String kbId,
            @RequestParam(required = false, defaultValue = "1") Long currentPage,
            @RequestParam(required = false, defaultValue = "10") Long pageCount,
            @RequestParam(required = false) String status) {

        if (currentPage == null) currentPage = 1L;
        if (pageCount == null) pageCount = 10L;

        List<KbFileAssociation> list = knowledgeBaseService.getFilesByKbId(kbId);

        if (status != null && !status.isEmpty()) {
            list = list.stream()
                    .filter(f -> status.equals(f.getStatus()))
                    .collect(java.util.stream.Collectors.toList());
        }

        int total = list.size();
        int start = (currentPage.intValue() - 1) * pageCount.intValue();
        int end = Math.min(start + pageCount.intValue(), total);
        List<KbFileAssociation> pageList = list.subList(start, end);

        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("list", pageList);

        return RestResult.success().data(result);
    }

    @PostMapping("/{kbId}/associate")
    @Operation(summary = "关联文件到知识库")
    public RestResult<Map<String, Object>> associateFiles(
            @PathVariable String kbId,
            @RequestBody Map<String, List<String>> request) {

        List<String> userFileIds = request.get("userFileIds");
        if (userFileIds == null || userFileIds.isEmpty()) {
            return RestResult.fail().message("请选择要关联的文件");
        }

        knowledgeBaseService.associateFiles(kbId, userFileIds);

        Map<String, Object> result = new HashMap<>();
        result.put("successCount", userFileIds.size());
        result.put("failedCount", 0);

        return RestResult.success().data(result);
    }

    @DeleteMapping("/{kbId}/files/{fileId}")
    @Operation(summary = "取消文件关联")
    public RestResult<Void> removeFileAssociation(
            @PathVariable String kbId,
            @PathVariable String fileId) {

        knowledgeBaseService.removeFileAssociation(kbId, fileId);
        return RestResult.success();
    }

    @GetMapping("/{kbId}/files/{fileId}/status")
    @Operation(summary = "获取文件索引状态")
    public RestResult<KbFileAssociation> getFileStatus(
            @PathVariable String kbId,
            @PathVariable String fileId) {

        KbFileAssociation association = knowledgeBaseService.getFileStatus(kbId, fileId);
        if (association == null) {
            return RestResult.fail().message("文件未关联到知识库");
        }
        return RestResult.success().data(association);
    }
}
