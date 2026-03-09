package com.qiwenshare.file.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qiwenshare.file.domain.KbPermission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface KbPermissionMapper extends BaseMapper<KbPermission> {

    @Select("SELECT * FROM kb_permission WHERE kb_id = #{kbId}")
    List<KbPermission> selectByKbId(@Param("kbId") String kbId);

    @Select("SELECT * FROM kb_permission WHERE kb_id = #{kbId} AND user_id = #{userId}")
    KbPermission selectByKbIdAndUserId(@Param("kbId") String kbId, @Param("userId") String userId);

    @Select("SELECT permission FROM kb_permission WHERE kb_id = #{kbId} AND user_id = #{userId}")
    String getPermission(@Param("kbId") String kbId, @Param("userId") String userId);
}
