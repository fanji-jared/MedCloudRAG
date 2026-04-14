package com.qiwenshare.file.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qiwenshare.file.domain.KbPermission;
import com.qiwenshare.file.domain.dto.KbPermissionDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface KbPermissionMapper extends BaseMapper<KbPermission> {

    @Select("SELECT kp.permission_id AS permissionId, kp.kb_id AS kbId, kp.user_id AS userId, " +
            "kp.authorized_by AS authorizedBy, kp.permission, kp.expire_time AS expireTime, " +
            "kp.remark, kp.create_time AS createTime, kp.update_time AS updateTime, " +
            "COALESCE(u.realName, u.username) AS userName, COALESCE(au.realName, au.username) AS authorizerName " +
            "FROM kb_permission kp " +
            "LEFT JOIN user u ON kp.user_id = u.userId " +
            "LEFT JOIN user au ON kp.authorized_by = au.userId " +
            "WHERE kp.kb_id = #{kbId} " +
            "ORDER BY kp.create_time DESC")
    List<KbPermissionDTO> selectDTOByKbId(@Param("kbId") String kbId);

    @Select("SELECT kp.permission_id AS permissionId, kp.kb_id AS kbId, kp.user_id AS userId, " +
            "kp.authorized_by AS authorizedBy, kp.permission, kp.expire_time AS expireTime, " +
            "kp.remark, kp.create_time AS createTime, kp.update_time AS updateTime, " +
            "kb.name AS kbName, kb.description AS kbDescription " +
            "FROM kb_permission kp " +
            "LEFT JOIN knowledge_base kb ON kp.kb_id = kb.kb_id " +
            "WHERE kp.user_id = #{userId} " +
            "AND (kp.expire_time IS NULL OR kp.expire_time > NOW()) " +
            "ORDER BY kp.create_time DESC")
    List<KbPermissionDTO> selectAuthorizedKbByUserId(@Param("userId") String userId);

    @Select("SELECT kp.permission_id AS permissionId, kp.kb_id AS kbId, kp.user_id AS userId, " +
            "kp.authorized_by AS authorizedBy, kp.permission, kp.expire_time AS expireTime, " +
            "kp.remark, kp.create_time AS createTime, kp.update_time AS updateTime " +
            "FROM kb_permission kp " +
            "WHERE kp.kb_id = #{kbId} AND kp.user_id = #{userId} " +
            "AND (kp.expire_time IS NULL OR kp.expire_time > NOW())")
    KbPermission selectValidPermission(@Param("kbId") String kbId, @Param("userId") String userId);

    @Select("SELECT permission FROM kb_permission " +
            "WHERE kb_id = #{kbId} AND user_id = #{userId} " +
            "AND (expire_time IS NULL OR expire_time > NOW())")
    String getValidPermission(@Param("kbId") String kbId, @Param("userId") String userId);

    @Select("SELECT kp.permission_id AS permissionId, kp.kb_id AS kbId, kp.user_id AS userId, " +
            "kp.authorized_by AS authorizedBy, kp.permission, kp.expire_time AS expireTime, " +
            "kp.remark, kp.create_time AS createTime, kp.update_time AS updateTime " +
            "FROM kb_permission kp " +
            "WHERE kp.kb_id = #{kbId} AND kp.user_id = #{userId}")
    KbPermission selectByKbIdAndUserId(@Param("kbId") String kbId, @Param("userId") String userId);

    @Select("SELECT kb_id FROM kb_permission " +
            "WHERE user_id = #{userId} " +
            "AND (expire_time IS NULL OR expire_time > NOW())")
    List<String> selectAccessibleKbIdsByUserId(@Param("userId") String userId);
}
