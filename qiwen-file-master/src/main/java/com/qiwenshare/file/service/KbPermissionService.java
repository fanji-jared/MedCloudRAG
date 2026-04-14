package com.qiwenshare.file.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qiwenshare.common.util.DateUtil;
import com.qiwenshare.file.domain.KbPermission;
import com.qiwenshare.file.domain.KnowledgeBase;
import com.qiwenshare.file.domain.dto.AuthorizeRequestDTO;
import com.qiwenshare.file.domain.dto.KbPermissionDTO;
import com.qiwenshare.file.mapper.KbPermissionMapper;
import com.qiwenshare.file.mapper.KnowledgeBaseMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
public class KbPermissionService extends ServiceImpl<KbPermissionMapper, KbPermission> {

    private static final String CACHE_PREFIX = "medcloud:kb:auth:";
    private static final long CACHE_TTL = 1;

    @Resource
    private KbPermissionMapper kbPermissionMapper;

    @Resource
    private KnowledgeBaseMapper knowledgeBaseMapper;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    public List<KbPermissionDTO> getPermissionsByKbId(String kbId) {
        List<KbPermissionDTO> permissions = kbPermissionMapper.selectDTOByKbId(kbId);
        for (KbPermissionDTO dto : permissions) {
            enrichPermissionDTO(dto);
        }
        return permissions;
    }

    public List<KbPermissionDTO> getAuthorizedKbByUserId(String userId) {
        List<KbPermissionDTO> permissions = kbPermissionMapper.selectAuthorizedKbByUserId(userId);
        for (KbPermissionDTO dto : permissions) {
            enrichPermissionDTO(dto);
        }
        return permissions;
    }

    public String getPermission(String kbId, String userId) {
        String cacheKey = CACHE_PREFIX + userId + ":" + kbId;
        
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return (String) cached;
        }

        String permission = kbPermissionMapper.getValidPermission(kbId, userId);
        
        if (permission != null) {
            redisTemplate.opsForValue().set(cacheKey, permission, CACHE_TTL, TimeUnit.HOURS);
        }
        
        return permission;
    }

    public KbPermission getValidPermissionEntity(String kbId, String userId) {
        return kbPermissionMapper.selectValidPermission(kbId, userId);
    }

    @Transactional
    public KbPermission authorize(String kbId, String authorizerId, AuthorizeRequestDTO request) {
        KnowledgeBase kb = knowledgeBaseMapper.selectById(kbId);
        if (kb == null) {
            throw new RuntimeException("知识库不存在");
        }

        if (!canAuthorize(kb, authorizerId)) {
            throw new RuntimeException("无权限进行授权操作");
        }

        validatePermission(request.getPermission());

        KbPermission existing = kbPermissionMapper.selectByKbIdAndUserId(kbId, request.getUserId());
        
        KbPermission permission;
        if (existing != null) {
            existing.setPermission(request.getPermission());
            existing.setExpireTime(request.getExpireTime());
            existing.setRemark(request.getRemark());
            existing.setAuthorizedBy(authorizerId);
            existing.setUpdateTime(DateUtil.getCurrentTime());
            updateById(existing);
            permission = existing;
        } else {
            permission = new KbPermission();
            permission.setKbId(kbId);
            permission.setUserId(request.getUserId());
            permission.setAuthorizedBy(authorizerId);
            permission.setPermission(request.getPermission());
            permission.setExpireTime(request.getExpireTime());
            permission.setRemark(request.getRemark());
            permission.setCreateTime(DateUtil.getCurrentTime());
            permission.setUpdateTime(DateUtil.getCurrentTime());
            save(permission);
        }

        clearPermissionCache(request.getUserId(), kbId);
        
        log.info("授权成功: kbId={}, userId={}, permission={}", kbId, request.getUserId(), request.getPermission());
        return permission;
    }

    @Transactional
    public void revoke(String kbId, String userId, String revokerId) {
        KnowledgeBase kb = knowledgeBaseMapper.selectById(kbId);
        if (kb == null) {
            throw new RuntimeException("知识库不存在");
        }

        if (!canAuthorize(kb, revokerId)) {
            throw new RuntimeException("无权限进行撤销授权操作");
        }

        KbPermission permission = kbPermissionMapper.selectByKbIdAndUserId(kbId, userId);
        if (permission == null) {
            throw new RuntimeException("授权记录不存在");
        }

        removeById(permission.getPermissionId());
        clearPermissionCache(userId, kbId);
        
        log.info("撤销授权成功: kbId={}, userId={}", kbId, userId);
    }

    @Transactional
    public KbPermission updatePermission(String kbId, String userId, String updaterId, AuthorizeRequestDTO request) {
        return authorize(kbId, updaterId, request);
    }

    public boolean canAuthorize(KnowledgeBase kb, String userId) {
        if (kb.getOwnerId().equals(userId)) {
            return true;
        }
        return false;
    }

    public boolean hasPermission(String kbId, String userId, String requiredPermission) {
        KnowledgeBase kb = knowledgeBaseMapper.selectById(kbId);
        if (kb == null) {
            return false;
        }

        if (kb.getOwnerId().equals(userId)) {
            return true;
        }

        String permission = getPermission(kbId, userId);
        if (permission == null) {
            return false;
        }

        return comparePermission(permission, requiredPermission) >= 0;
    }

    private int comparePermission(String p1, String p2) {
        int level1 = getPermissionLevel(p1);
        int level2 = getPermissionLevel(p2);
        return Integer.compare(level1, level2);
    }

    private int getPermissionLevel(String permission) {
        if (permission == null) return 0;
        switch (permission) {
            case "query_only": return 1;
            case "read": return 2;
            case "full": return 3;
            case "collaborate": return 4;
            default: return 0;
        }
    }

    private void validatePermission(String permission) {
        if (permission == null || permission.isEmpty()) {
            throw new RuntimeException("权限级别不能为空");
        }
        if (!permission.equals("query_only") && !permission.equals("read") 
            && !permission.equals("full") && !permission.equals("collaborate")) {
            throw new RuntimeException("无效的权限级别: " + permission);
        }
    }

    private void clearPermissionCache(String userId, String kbId) {
        String cacheKey = CACHE_PREFIX + userId + ":" + kbId;
        redisTemplate.delete(cacheKey);
    }

    private void enrichPermissionDTO(KbPermissionDTO dto) {
        String permission = dto.getPermission();
        if (permission != null) {
            dto.setPermissionName(getPermissionName(permission));
        }

        Date expireTime = dto.getExpireTime();
        if (expireTime == null) {
            dto.setPermanent(true);
            dto.setExpired(false);
        } else {
            dto.setPermanent(false);
            dto.setExpired(expireTime.before(new Date()));
        }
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

    public List<String> getUserAccessibleKbIds(String userId) {
        List<String> ownedKbIds = knowledgeBaseMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<KnowledgeBase>()
                        .eq(KnowledgeBase::getOwnerId, userId)
                        .select(KnowledgeBase::getKbId)
        ).stream().map(KnowledgeBase::getKbId).collect(Collectors.toList());

        List<String> permittedKbIds = kbPermissionMapper.selectAccessibleKbIdsByUserId(userId);
        if (permittedKbIds == null) {
            permittedKbIds = new ArrayList<>();
        }

        List<String> publicKbIds = knowledgeBaseMapper.selectPublicKnowledgeBases().stream()
                .map(KnowledgeBase::getKbId).collect(Collectors.toList());

        List<String> allKbIds = new ArrayList<>(ownedKbIds);
        for (String kbId : permittedKbIds) {
            if (!allKbIds.contains(kbId)) {
                allKbIds.add(kbId);
            }
        }
        for (String kbId : publicKbIds) {
            if (!allKbIds.contains(kbId)) {
                allKbIds.add(kbId);
            }
        }

        return allKbIds;
    }

    public boolean canAccessKb(String kbId, String userId) {
        KnowledgeBase kb = knowledgeBaseMapper.selectById(kbId);
        if (kb == null) {
            return false;
        }

        if (kb.getOwnerId() != null && kb.getOwnerId().equals(userId)) {
            return true;
        }

        if ("public".equals(kb.getVisibility())) {
            return true;
        }

        if ("shared".equals(kb.getVisibility())) {
            String permission = getPermission(kbId, userId);
            return permission != null;
        }

        return false;
    }
}
