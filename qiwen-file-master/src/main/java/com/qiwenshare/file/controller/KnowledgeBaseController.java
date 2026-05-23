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
import com.qiwenshare.file.service.SystemConfigService;
import com.qiwenshare.file.service.UserService;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.LinkedHashMap;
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

    @Resource
    private SystemConfigService systemConfigService;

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
    public RestResult<KnowledgeBase> update(@PathVariable String kbId, @RequestBody Map<String, Object> updateMap) {
        JwtUser jwtUser = requireLogin();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }
        if (!kbPermissionService.hasPermission(kbId, jwtUser.getUserId(), "collaborate")) {
            return RestResult.fail().message("您没有权限执行此操作");
        }

        KnowledgeBase existing = knowledgeBaseService.getById(kbId);
        if (existing == null) {
            return RestResult.fail().message("知识库不存在");
        }

        KnowledgeBase kb = new KnowledgeBase();
        if (updateMap.containsKey("name")) kb.setName((String) updateMap.get("name"));
        if (updateMap.containsKey("description")) kb.setDescription((String) updateMap.get("description"));
        if (updateMap.containsKey("visibility")) kb.setVisibility((String) updateMap.get("visibility"));
        if (updateMap.containsKey("parseMode")) kb.setParseMode((String) updateMap.get("parseMode"));
        if (updateMap.containsKey("embeddingModel")) kb.setEmbeddingModel((String) updateMap.get("embeddingModel"));
        if (updateMap.containsKey("llmModel")) kb.setLlmModel((String) updateMap.get("llmModel"));
        if (updateMap.containsKey("promptTemplate")) kb.setPromptTemplate((String) updateMap.get("promptTemplate"));
        if (updateMap.containsKey("chunkSize") && updateMap.get("chunkSize") != null) {
            kb.setChunkSize(((Number) updateMap.get("chunkSize")).intValue());
        }
        if (updateMap.containsKey("topK") && updateMap.get("topK") != null) {
            kb.setTopK(((Number) updateMap.get("topK")).intValue());
        }
        if (updateMap.containsKey("parserConfig") && updateMap.get("parserConfig") != null) {
            kb.setParserConfig(JSON.toJSONString(updateMap.get("parserConfig")));
        }

        KnowledgeBase updated = knowledgeBaseService.updateKnowledgeBase(kbId, kb);
        return RestResult.success().data(updated);
    }

    @DeleteMapping("/{kbId}")
    @Operation(summary = "删除知识库")
    public RestResult<Void> delete(@PathVariable String kbId) {
        JwtUser jwtUser = requireLogin();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }
        KnowledgeBase kbToDelete = knowledgeBaseService.getById(kbId);
        if (kbToDelete == null) {
            return RestResult.fail().message("知识库不存在");
        }
        if (!kbToDelete.getOwnerId().equals(jwtUser.getUserId())) {
            UserBean currentUser = userService.getById(jwtUser.getUserId());
            if (currentUser == null || !"admin".equals(currentUser.getRole())) {
                return RestResult.fail().message("只有知识库所有者或管理员才能删除");
            }
        }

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

        JwtUser jwtUser = requireLogin();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }
        if (!kbPermissionService.canAccessKb(kbId, jwtUser.getUserId())) {
            return RestResult.fail().message("您没有权限访问该知识库");
        }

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

        JwtUser jwtUser = requireLogin();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }
        if (!kbPermissionService.hasPermission(kbId, jwtUser.getUserId(), "collaborate")) {
            return RestResult.fail().message("您没有权限执行此操作");
        }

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

        JwtUser jwtUser = requireLogin();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }
        if (!kbPermissionService.hasPermission(kbId, jwtUser.getUserId(), "collaborate")) {
            return RestResult.fail().message("您没有权限执行此操作");
        }

        knowledgeBaseService.removeFileAssociation(kbId, fileId);
        return RestResult.success();
    }

    @GetMapping("/{kbId}/files/{fileId}/status")
    @Operation(summary = "获取文件索引状态")
    public RestResult<KbFileAssociation> getFileStatus(
            @PathVariable String kbId,
            @PathVariable String fileId) {

        JwtUser jwtUser = requireLogin();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }
        if (!kbPermissionService.canAccessKb(kbId, jwtUser.getUserId())) {
            return RestResult.fail().message("您没有权限访问该知识库");
        }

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

        JwtUser jwtUser = requireLogin();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }
        if (!kbPermissionService.canAccessKb(kbId, jwtUser.getUserId())) {
            return RestResult.fail().message("您没有权限访问该知识库");
        }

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

        JwtUser jwtUser = requireLogin();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }
        if (!kbPermissionService.hasPermission(kbId, jwtUser.getUserId(), "collaborate")) {
            return RestResult.fail().message("您没有权限执行此操作");
        }

        knowledgeBaseService.enableFile(kbId, fileId);
        return RestResult.success();
    }

    @PutMapping("/{kbId}/files/{fileId}/disable")
    @Operation(summary = "禁用文件")
    public RestResult<Void> disableFile(
            @PathVariable String kbId,
            @PathVariable String fileId) {

        JwtUser jwtUser = requireLogin();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }
        if (!kbPermissionService.hasPermission(kbId, jwtUser.getUserId(), "collaborate")) {
            return RestResult.fail().message("您没有权限执行此操作");
        }

        knowledgeBaseService.disableFile(kbId, fileId);
        return RestResult.success();
    }

    @PutMapping("/{kbId}/files/{fileId}/parse")
    @Operation(summary = "触发文件解析")
    public RestResult<Void> parseFile(
            @PathVariable String kbId,
            @PathVariable String fileId) {

        JwtUser jwtUser = requireLogin();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }
        if (!kbPermissionService.hasPermission(kbId, jwtUser.getUserId(), "collaborate")) {
            return RestResult.fail().message("您没有权限执行此操作");
        }

        knowledgeBaseService.parseFile(kbId, fileId);
        return RestResult.success();
    }

    @PutMapping("/{kbId}/files/batch/enable")
    @Operation(summary = "批量启用文件")
    public RestResult<Map<String, Object>> batchEnableFiles(
            @PathVariable String kbId,
            @RequestBody Map<String, List<String>> request) {

        JwtUser jwtUser = requireLogin();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }
        if (!kbPermissionService.hasPermission(kbId, jwtUser.getUserId(), "collaborate")) {
            return RestResult.fail().message("您没有权限执行此操作");
        }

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

        JwtUser jwtUser = requireLogin();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }
        if (!kbPermissionService.hasPermission(kbId, jwtUser.getUserId(), "collaborate")) {
            return RestResult.fail().message("您没有权限执行此操作");
        }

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

        JwtUser jwtUser = requireLogin();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }
        if (!kbPermissionService.hasPermission(kbId, jwtUser.getUserId(), "collaborate")) {
            return RestResult.fail().message("您没有权限执行此操作");
        }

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

        JwtUser jwtUser = requireLogin();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }
        if (!kbPermissionService.hasPermission(kbId, jwtUser.getUserId(), "collaborate")) {
            return RestResult.fail().message("您没有权限执行此操作");
        }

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

        JwtUser jwtUser = requireLogin();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }
        if (!kbPermissionService.canAccessKb(kbId, jwtUser.getUserId())) {
            return RestResult.fail().message("您没有权限访问该知识库");
        }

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

        JwtUser jwtUser = requireLogin();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }
        if (!kbPermissionService.canAccessKb(kbId, jwtUser.getUserId())) {
            return RestResult.fail().message("您没有权限访问该知识库");
        }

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
        JwtUser jwtUser = requireLogin();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }
        if (!kbPermissionService.hasPermission(kbId, jwtUser.getUserId(), "full")) {
            return RestResult.fail().message("您没有权限执行此操作");
        }

        knowledgeBaseService.enableKnowledgeBase(kbId);
        return RestResult.success();
    }

    @PutMapping("/{kbId}/disable")
    @Operation(summary = "禁用知识库")
    public RestResult<Void> disableKnowledgeBase(@PathVariable String kbId) {
        JwtUser jwtUser = requireLogin();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }
        if (!kbPermissionService.hasPermission(kbId, jwtUser.getUserId(), "full")) {
            return RestResult.fail().message("您没有权限执行此操作");
        }

        knowledgeBaseService.disableKnowledgeBase(kbId);
        return RestResult.success();
    }

    @PutMapping("/batch/enable")
    @Operation(summary = "批量启用知识库")
    public RestResult<Map<String, Object>> batchEnableKnowledgeBases(
            @RequestBody Map<String, List<String>> request) {

        JwtUser jwtUser = requireLogin();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }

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

        JwtUser jwtUser = requireLogin();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }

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

    @GetMapping("/{kbId}/chat-config")
    @Operation(summary = "获取知识库对话配置")
    public RestResult<Map<String, Object>> getChatConfig(@PathVariable String kbId) {
        JwtUser jwtUser = requireLogin();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }
        if (!kbPermissionService.canAccessKb(kbId, jwtUser.getUserId())) {
            return RestResult.fail().message("您没有权限访问该知识库");
        }

        KnowledgeBase kb = knowledgeBaseService.getById(kbId);
        if (kb == null) {
            return RestResult.fail().message("知识库不存在");
        }

        Map<String, Object> chatConfig = new LinkedHashMap<>();

        Map<String, String> ragDefaults = systemConfigService.getConfigsByGroup("rag_defaults");

        chatConfig.put("llm_model", kb.getLlmModel() != null ? kb.getLlmModel() :
                systemConfigService.getConfigValue("ragflow", "default_llm_model"));
        chatConfig.put("prompt_template", kb.getPromptTemplate() != null ? kb.getPromptTemplate() :
                systemConfigService.getConfigValue("ragflow", "default_prompt_template"));

        if (kb.getChatConfig() != null && !kb.getChatConfig().isEmpty()) {
            try {
                Map<String, Object> savedConfig = JSON.parseObject(kb.getChatConfig(), Map.class);
                chatConfig.putAll(savedConfig);
            } catch (Exception e) {
                log.warn("解析知识库chat_config失败: kbId={}", kbId, e);
            }
        }

        if (!chatConfig.containsKey("top_n")) {
            chatConfig.put("top_n", 6);
        }
        if (!chatConfig.containsKey("top_k")) {
            chatConfig.put("top_k", kb.getTopK() != null ? kb.getTopK() : 5);
        }
        if (!chatConfig.containsKey("similarity_threshold")) {
            chatConfig.put("similarity_threshold", 0.1);
        }
        if (!chatConfig.containsKey("vector_similarity_weight")) {
            chatConfig.put("vector_similarity_weight", 0.3);
        }
        if (!chatConfig.containsKey("temperature")) {
            chatConfig.put("temperature", ragDefaults != null && ragDefaults.containsKey("temperature") ?
                    Double.parseDouble(ragDefaults.get("temperature")) : 0.7);
        }
        if (!chatConfig.containsKey("top_p")) {
            chatConfig.put("top_p", ragDefaults != null && ragDefaults.containsKey("top_p") ?
                    Double.parseDouble(ragDefaults.get("top_p")) : 0.9);
        }
        if (!chatConfig.containsKey("max_tokens")) {
            chatConfig.put("max_tokens", ragDefaults != null && ragDefaults.containsKey("max_tokens") ?
                    Integer.parseInt(ragDefaults.get("max_tokens")) : 2048);
        }
        if (!chatConfig.containsKey("adjustable_params")) {
            chatConfig.put("adjustable_params", java.util.Arrays.asList("temperature", "top_p", "freedom_level"));
        }
        if (!chatConfig.containsKey("description")) {
            String defaultDescription = systemConfigService.getConfigValue("ragflow", "default_assistant_description");
            chatConfig.put("description", defaultDescription != null && !defaultDescription.isEmpty() ?
                defaultDescription : "基于智能医疗网盘系统的AI助手，专注于" + kb.getName() + "领域的知识问答");
        }
        if (!chatConfig.containsKey("opener")) {
            String defaultOpener = systemConfigService.getConfigValue("ragflow", "default_opener");
            chatConfig.put("opener", defaultOpener != null && !defaultOpener.isEmpty() ?
                defaultOpener : "您好！我是" + kb.getName() + "的AI助手，有什么可以帮您的吗？");
        }
        if (!chatConfig.containsKey("empty_response")) {
            String defaultEmptyResponse = systemConfigService.getConfigValue("ragflow", "default_empty_response");
            chatConfig.put("empty_response", defaultEmptyResponse != null && !defaultEmptyResponse.isEmpty() ?
                defaultEmptyResponse : "抱歉，在知识库中未找到与您问题相关的内容。请尝试换一种方式提问。");
        }

        return RestResult.success().data(chatConfig);
    }

    @PutMapping("/{kbId}/chat-config")
    @Operation(summary = "保存知识库对话配置")
    public RestResult<Void> saveChatConfig(@PathVariable String kbId, @RequestBody Map<String, Object> configMap) {
        JwtUser jwtUser = requireLogin();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }
        if (!kbPermissionService.hasPermission(kbId, jwtUser.getUserId(), "collaborate")) {
            return RestResult.fail().message("您没有权限执行此操作");
        }

        KnowledgeBase kb = knowledgeBaseService.getById(kbId);
        if (kb == null) {
            return RestResult.fail().message("知识库不存在");
        }

        try {
            Map<String, Object> chatConfig = new LinkedHashMap<>();

            if (kb.getChatConfig() != null && !kb.getChatConfig().isEmpty()) {
                chatConfig.putAll(JSON.parseObject(kb.getChatConfig(), Map.class));
            }

            chatConfig.putAll(configMap);

            String chatConfigJson = JSON.toJSONString(chatConfig);
            kb.setChatConfig(chatConfigJson);

            if (configMap.containsKey("llm_model")) {
                kb.setLlmModel((String) configMap.get("llm_model"));
            }
            if (configMap.containsKey("prompt_template")) {
                kb.setPromptTemplate((String) configMap.get("prompt_template"));
            }

            knowledgeBaseService.updateKnowledgeBase(kbId, kb);

            log.info("保存知识库对话配置成功: kbId={}", kbId);
            return RestResult.success().message("保存成功");
        } catch (Exception e) {
            log.error("保存知识库对话配置失败: kbId={}", kbId, e);
            return RestResult.fail().message("保存失败: " + e.getMessage());
        }
    }

    private RestResult<Void> checkLoginAndPermission(String kbId, String requiredPermission) {
        JwtUser jwtUser = SessionUtil.getSession();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }
        if (!kbPermissionService.hasPermission(kbId, jwtUser.getUserId(), requiredPermission)) {
            return RestResult.fail().message("您没有权限执行此操作");
        }
        return null;
    }

    private RestResult<Void> checkLoginAndAccess(String kbId) {
        JwtUser jwtUser = SessionUtil.getSession();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }
        if (!kbPermissionService.canAccessKb(kbId, jwtUser.getUserId())) {
            return RestResult.fail().message("您没有权限访问该知识库");
        }
        return null;
    }

    private JwtUser requireLogin() {
        return SessionUtil.getSession();
    }
}
