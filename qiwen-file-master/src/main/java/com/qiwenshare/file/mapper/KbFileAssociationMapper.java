package com.qiwenshare.file.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qiwenshare.file.domain.KbFileAssociation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface KbFileAssociationMapper extends BaseMapper<KbFileAssociation> {

    @Select("SELECT * FROM kb_file_association WHERE kb_id = #{kbId} AND user_file_id = #{userFileId}")
    KbFileAssociation selectByKbIdAndUserFileId(@Param("kbId") String kbId, @Param("userFileId") String userFileId);

    @Select("SELECT * FROM kb_file_association WHERE kb_id = #{kbId}")
    List<KbFileAssociation> selectByKbId(@Param("kbId") String kbId);

    @Select("SELECT * FROM kb_file_association WHERE user_file_id = #{userFileId}")
    List<KbFileAssociation> selectByUserFileId(@Param("userFileId") String userFileId);
}
