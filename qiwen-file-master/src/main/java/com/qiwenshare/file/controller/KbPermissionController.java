package com.qiwenshare.file.controller;

import com.qiwenshare.common.result.RestResult;
import com.qiwenshare.common.util.security.JwtUser;
import com.qiwenshare.common.util.security.SessionUtil;
import com.qiwenshare.file.domain.KbPermission;
import com.qiwenshare.file.domain.dto.AuthorizeRequestDTO;
import com.qiwenshare.file.domain.dto.KbPermissionDTO;
import com.qiwenshare.file.service.KbPermissionService;
import com.qiwenshare.file.service.KnowledgeBaseService;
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
@Tag(name = "kb-permission", description = "知识库授权管理接口")
public class KbPermissionController {

    @Resource
    private KbPermissionService kbPermissionService;

    @Resource
    private KnowledgeBaseService knowledgeBaseService;

    @PostMapping("/{kbId}/authorize")
    @Operation(summary = "授权用户访问知识库")
    public RestResult<KbPermission> authorize(
            @PathVariable String kbId,
            @RequestBody AuthorizeRequestDTO request) {
        
        JwtUser jwtUser = SessionUtil.getSession();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }

        try {
            KbPermission permission = kbPermissionService.authorize(kbId, jwtUser.getUserId(), request);
            return RestResult.success().data(permission);
        } catch (Exception e) {
            log.error("授权失败: {}", e.getMessage(), e);
            return RestResult.fail().message(e.getMessage());
        }
    }

    @PutMapping("/{kbId}/authorize/{userId}")
    @Operation(summary = "修改用户授权设置")
    public RestResult<KbPermission> updateAuthorization(
            @PathVariable String kbId,
            @PathVariable String userId,
            @RequestBody AuthorizeRequestDTO request) {
        
        JwtUser jwtUser = SessionUtil.getSession();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }

        try {
            KbPermission permission = kbPermissionService.updatePermission(kbId, userId, jwtUser.getUserId(), request);
            return RestResult.success().data(permission);
        } catch (Exception e) {
            log.error("修改授权失败: {}", e.getMessage(), e);
            return RestResult.fail().message(e.getMessage());
        }
    }

    @DeleteMapping("/{kbId}/authorize/{userId}")
    @Operation(summary = "撤销用户授权")
    public RestResult<Void> revokeAuthorization(
            @PathVariable String kbId,
            @PathVariable String userId) {
        
        JwtUser jwtUser = SessionUtil.getSession();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }

        try {
            kbPermissionService.revoke(kbId, userId, jwtUser.getUserId());
            return RestResult.success();
        } catch (Exception e) {
            log.error("撤销授权失败: {}", e.getMessage(), e);
            return RestResult.fail().message(e.getMessage());
        }
    }

    @GetMapping("/{kbId}/authorizations")
    @Operation(summary = "获取知识库授权列表")
    public RestResult<List<KbPermissionDTO>> getAuthorizations(@PathVariable String kbId) {
        JwtUser jwtUser = SessionUtil.getSession();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }

        List<KbPermissionDTO> permissions = kbPermissionService.getPermissionsByKbId(kbId);
        return RestResult.success().data(permissions);
    }

    @GetMapping("/authorized")
    @Operation(summary = "获取我被授权的知识库列表")
    public RestResult<List<KbPermissionDTO>> getAuthorizedKbList() {
        JwtUser jwtUser = SessionUtil.getSession();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }

        List<KbPermissionDTO> permissions = kbPermissionService.getAuthorizedKbByUserId(jwtUser.getUserId());
        return RestResult.success().data(permissions);
    }

    @GetMapping("/{kbId}/permission")
    @Operation(summary = "检查当前用户对知识库的权限")
    public RestResult<Map<String, Object>> checkPermission(@PathVariable String kbId) {
        JwtUser jwtUser = SessionUtil.getSession();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }

        String permission = kbPermissionService.getPermission(kbId, jwtUser.getUserId());
        
        Map<String, Object> result = new HashMap<>();
        result.put("kbId", kbId);
        result.put("userId", jwtUser.getUserId());
        result.put("permission", permission);
        result.put("hasAccess", permission != null);
        
        if (permission != null) {
            result.put("permissionName", getPermissionName(permission));
            result.put("canQuery", true);
            result.put("canViewSource", canViewSource(permission));
            result.put("canDownload", canDownload(permission));
            result.put("canManage", canManage(permission));
        } else {
            result.put("canQuery", false);
            result.put("canViewSource", false);
            result.put("canDownload", false);
            result.put("canManage", false);
        }

        return RestResult.success().data(result);
    }

    private String getPermissionName(String permission) {
        if (permission == null) return "";
        switch (permission) {
            case "query_only": return "仅提问";
            case "read": return "标准访问";
            case "full": return "完整访问";
            case "collaborate": return "协作管理";
            default: return permission;
        }
    }

    private boolean canViewSource(String permission) {
        return "read".equals(permission) || "full".equals(permission) || "collaborate".equals(permission);
    }

    private boolean canDownload(String permission) {
        return "full".equals(permission) || "collaborate".equals(permission);
    }

    private boolean canManage(String permission) {
        return "collaborate".equals(permission);
    }
}
