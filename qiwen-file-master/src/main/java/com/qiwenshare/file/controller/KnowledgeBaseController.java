package com.qiwenshare.file.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qiwenshare.common.result.RestResult;
import com.qiwenshare.common.util.security.JwtUser;
import com.qiwenshare.common.util.security.SessionUtil;
import com.qiwenshare.file.domain.KbFileAssociation;
import com.qiwenshare.file.domain.KbPermission;
import com.qiwenshare.file.domain.KnowledgeBase;
import com.qiwenshare.file.domain.dto.AuthorizeRequestDTO;
import com.qiwenshare.file.domain.dto.KbPermissionDTO;
import com.qiwenshare.file.domain.user.UserBean;
import com.qiwenshare.file.service.KbPermissionService;
import com.qiwenshare.file.service.KnowledgeBaseService;
import com.qiwenshare.file.service.UserService;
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
@RequestMapping("/api/knowledge")
@Tag(name = "knowledge", description = "知识库管理接口")
public class KnowledgeBaseController {

    @Resource
    private KnowledgeBaseService knowledgeBaseService;

    @Resource
    private KbPermissionService kbPermissionService;

    @Resource
    private UserService userService;

    @PostMapping("/permission/grant")
    @Operation(summary = "授予知识库权限")
    public RestResult<KbPermission> grantPermission(@RequestBody Map<String, String> request) {
        JwtUser jwtUser = SessionUtil.getSession();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }

        String kbId = request.get("kbId");
        String userId = request.get("userId");
        String permissionLevel = request.get("permissionLevel");

        if (kbId == null || userId == null || permissionLevel == null) {
            return RestResult.fail().message("参数不完整");
        }

        KnowledgeBase kb = knowledgeBaseService.getById(kbId);
        if (kb == null) {
            return RestResult.fail().message("知识库不存在");
        }

        if (!kb.getOwnerId().equals(jwtUser.getUserId())) {
            UserBean currentUser = userService.getById(jwtUser.getUserId());
            if (currentUser == null || !"admin".equals(currentUser.getRole())) {
                return RestResult.fail().message("只有知识库所有者或管理员才能授权");
            }
        }

        try {
            AuthorizeRequestDTO authRequest = new AuthorizeRequestDTO();
            authRequest.setUserId(userId);
            authRequest.setPermission(permissionLevel);
            KbPermission permission = kbPermissionService.authorize(kbId, jwtUser.getUserId(), authRequest);
            return RestResult.success().data(permission);
        } catch (Exception e) {
            log.error("授权失败: {}", e.getMessage(), e);
            return RestResult.fail().message(e.getMessage());
        }
    }

    @DeleteMapping("/permission/revoke")
    @Operation(summary = "撤销知识库权限")
    public RestResult<Void> revokePermission(@RequestParam String kbId, @RequestParam String userId) {
        JwtUser jwtUser = SessionUtil.getSession();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }

        KnowledgeBase kb = knowledgeBaseService.getById(kbId);
        if (kb == null) {
            return RestResult.fail().message("知识库不存在");
        }

        if (!kb.getOwnerId().equals(jwtUser.getUserId())) {
            UserBean currentUser = userService.getById(jwtUser.getUserId());
            if (currentUser == null || !"admin".equals(currentUser.getRole())) {
                return RestResult.fail().message("只有知识库所有者或管理员才能撤销权限");
            }
        }

        try {
            kbPermissionService.revoke(kbId, userId, jwtUser.getUserId());
            return RestResult.success();
        } catch (Exception e) {
            log.error("撤销权限失败: {}", e.getMessage(), e);
            return RestResult.fail().message(e.getMessage());
        }
    }

    @GetMapping("/permission/list")
    @Operation(summary = "获取知识库权限列表")
    public RestResult<List<KbPermissionDTO>> listPermissions(@RequestParam String kbId) {
        JwtUser jwtUser = SessionUtil.getSession();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }

        List<KbPermissionDTO> permissions = kbPermissionService.getPermissionsByKbId(kbId);
        return RestResult.success().data(permissions);
    }

    @GetMapping("/list")
    @Operation(summary = "获取知识库列表")
    public RestResult<Map<String, Object>> list(
            @RequestParam(required = false, defaultValue = "1") Long currentPage,
            @RequestParam(required = false, defaultValue = "10") Long pageCount,
            @RequestParam(required = false) String keyword) {

        if (currentPage == null) currentPage = 1L;
        if (pageCount == null) pageCount = 10L;

        JwtUser jwtUser = SessionUtil.getSession();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }

        String userId = jwtUser.getUserId();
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
        JwtUser jwtUser = SessionUtil.getSession();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }

        KnowledgeBase kb = knowledgeBaseService.getById(kbId);
        if (kb == null) {
            return RestResult.fail().message("知识库不存在");
        }

        if (!kbPermissionService.canAccessKb(kbId, jwtUser.getUserId())) {
            return RestResult.fail().message("您没有权限访问该知识库");
        }

        return RestResult.success().data(kb);
    }

    @PostMapping("/create")
    @Operation(summary = "创建知识库")
    public RestResult<KnowledgeBase> create(@RequestBody KnowledgeBase kb) {
        JwtUser jwtUser = SessionUtil.getSession();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }

        kb.setOwnerId(jwtUser.getUserId());
        KnowledgeBase created = knowledgeBaseService.createKnowledgeBase(kb);
        return RestResult.success().data(created);
    }

    @PutMapping("/{kbId}")
    @Operation(summary = "更新知识库")
    public RestResult<KnowledgeBase> update(@PathVariable String kbId, @RequestBody KnowledgeBase kb) {
        KnowledgeBase existing = knowledgeBaseService.getById(kbId);
        if (existing == null) {
            return RestResult.fail().message("知识库不存在");
        }

        KnowledgeBase updated = knowledgeBaseService.updateKnowledgeBase(kbId, kb);
        return RestResult.success().data(updated);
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

    @GetMapping("/{kbId}/files/{fileId}/detail")
    @Operation(summary = "获取文件解析详情")
    public RestResult<Map<String, Object>> getFileDetail(
            @PathVariable String kbId,
            @PathVariable String fileId) {

        Map<String, Object> detail = knowledgeBaseService.getFileDetail(kbId, fileId);
        if (detail == null) {
            return RestResult.fail().message("文件未关联到知识库");
        }
        return RestResult.success().data(detail);
    }

    @PutMapping("/{kbId}/files/{fileId}/enable")
    @Operation(summary = "启用文件")
    public RestResult<Void> enableFile(
            @PathVariable String kbId,
            @PathVariable String fileId) {

        knowledgeBaseService.enableFile(kbId, fileId);
        return RestResult.success();
    }

    @PutMapping("/{kbId}/files/{fileId}/disable")
    @Operation(summary = "禁用文件")
    public RestResult<Void> disableFile(
            @PathVariable String kbId,
            @PathVariable String fileId) {

        knowledgeBaseService.disableFile(kbId, fileId);
        return RestResult.success();
    }

    @PutMapping("/{kbId}/files/{fileId}/parse")
    @Operation(summary = "触发文件解析")
    public RestResult<Void> parseFile(
            @PathVariable String kbId,
            @PathVariable String fileId) {

        knowledgeBaseService.parseFile(kbId, fileId);
        return RestResult.success();
    }

    @PutMapping("/{kbId}/files/batch/enable")
    @Operation(summary = "批量启用文件")
    public RestResult<Map<String, Object>> batchEnableFiles(
            @PathVariable String kbId,
            @RequestBody Map<String, List<String>> request) {

        List<String> fileIds = request.get("fileIds");
        if (fileIds == null || fileIds.isEmpty()) {
            return RestResult.fail().message("请选择要启用的文件");
        }

        int successCount = knowledgeBaseService.batchEnableFiles(kbId, fileIds);
        Map<String, Object> result = new HashMap<>();
        result.put("successCount", successCount);
        result.put("failedCount", fileIds.size() - successCount);

        return RestResult.success().data(result);
    }

    @PutMapping("/{kbId}/files/batch/disable")
    @Operation(summary = "批量禁用文件")
    public RestResult<Map<String, Object>> batchDisableFiles(
            @PathVariable String kbId,
            @RequestBody Map<String, List<String>> request) {

        List<String> fileIds = request.get("fileIds");
        if (fileIds == null || fileIds.isEmpty()) {
            return RestResult.fail().message("请选择要禁用的文件");
        }

        int successCount = knowledgeBaseService.batchDisableFiles(kbId, fileIds);
        Map<String, Object> result = new HashMap<>();
        result.put("successCount", successCount);
        result.put("failedCount", fileIds.size() - successCount);

        return RestResult.success().data(result);
    }

    @PutMapping("/{kbId}/files/batch/parse")
    @Operation(summary = "批量触发文件解析")
    public RestResult<Map<String, Object>> batchParseFiles(
            @PathVariable String kbId,
            @RequestBody Map<String, List<String>> request) {

        List<String> fileIds = request.get("fileIds");
        if (fileIds == null || fileIds.isEmpty()) {
            return RestResult.fail().message("请选择要解析的文件");
        }

        int successCount = knowledgeBaseService.batchParseFiles(kbId, fileIds);
        Map<String, Object> result = new HashMap<>();
        result.put("successCount", successCount);
        result.put("failedCount", fileIds.size() - successCount);

        return RestResult.success().data(result);
    }

    @DeleteMapping("/{kbId}/files/batch")
    @Operation(summary = "批量移除文件关联")
    public RestResult<Map<String, Object>> batchRemoveFiles(
            @PathVariable String kbId,
            @RequestBody Map<String, List<String>> request) {

        List<String> fileIds = request.get("fileIds");
        if (fileIds == null || fileIds.isEmpty()) {
            return RestResult.fail().message("请选择要移除的文件");
        }

        int successCount = knowledgeBaseService.batchRemoveFileAssociations(kbId, fileIds);
        Map<String, Object> result = new HashMap<>();
        result.put("successCount", successCount);
        result.put("failedCount", fileIds.size() - successCount);

        return RestResult.success().data(result);
    }

    @GetMapping("/{kbId}/files/{fileId}/progress")
    @Operation(summary = "获取文件解析进度")
    public RestResult<Map<String, Object>> getFileParsingProgress(
            @PathVariable String kbId,
            @PathVariable String fileId) {

        Map<String, Object> progress = knowledgeBaseService.getDocumentParsingProgress(kbId, fileId);
        if (progress == null) {
            return RestResult.fail().message("文件未关联到知识库");
        }
        return RestResult.success().data(progress);
    }

    @GetMapping("/{kbId}/files/{fileId}/chunks")
    @Operation(summary = "获取文件分块列表")
    public RestResult<Map<String, Object>> getFileChunks(
            @PathVariable String kbId,
            @PathVariable String fileId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {

        List<Map<String, Object>> chunks = knowledgeBaseService.getDocumentChunks(kbId, fileId, page, pageSize);
        int totalCount = knowledgeBaseService.getDocumentChunkCount(kbId, fileId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", chunks);
        result.put("total", totalCount);
        result.put("page", page);
        result.put("pageSize", pageSize);

        return RestResult.success().data(result);
    }

    @PutMapping("/{kbId}/enable")
    @Operation(summary = "启用知识库")
    public RestResult<Void> enableKnowledgeBase(@PathVariable String kbId) {
        knowledgeBaseService.enableKnowledgeBase(kbId);
        return RestResult.success();
    }

    @PutMapping("/{kbId}/disable")
    @Operation(summary = "禁用知识库")
    public RestResult<Void> disableKnowledgeBase(@PathVariable String kbId) {
        knowledgeBaseService.disableKnowledgeBase(kbId);
        return RestResult.success();
    }

    @PutMapping("/batch/enable")
    @Operation(summary = "批量启用知识库")
    public RestResult<Map<String, Object>> batchEnableKnowledgeBases(
            @RequestBody Map<String, List<String>> request) {

        List<String> kbIds = request.get("kbIds");
        if (kbIds == null || kbIds.isEmpty()) {
            return RestResult.fail().message("请选择要启用的知识库");
        }

        int successCount = knowledgeBaseService.batchEnableKnowledgeBases(kbIds);
        Map<String, Object> result = new HashMap<>();
        result.put("successCount", successCount);
        result.put("failedCount", kbIds.size() - successCount);

        return RestResult.success().data(result);
    }

    @PutMapping("/batch/disable")
    @Operation(summary = "批量禁用知识库")
    public RestResult<Map<String, Object>> batchDisableKnowledgeBases(
            @RequestBody Map<String, List<String>> request) {

        List<String> kbIds = request.get("kbIds");
        if (kbIds == null || kbIds.isEmpty()) {
            return RestResult.fail().message("请选择要禁用的知识库");
        }

        int successCount = knowledgeBaseService.batchDisableKnowledgeBases(kbIds);
        Map<String, Object> result = new HashMap<>();
        result.put("successCount", successCount);
        result.put("failedCount", kbIds.size() - successCount);

        return RestResult.success().data(result);
    }
}
