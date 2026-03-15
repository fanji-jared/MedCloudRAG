package com.qiwenshare.file.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qiwenshare.file.domain.KbFileAssociation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface KbFileAssociationMapper extends BaseMapper<KbFileAssociation> {

    @Select("SELECT associationId, kbId, userFileId, status, indexedTime, chunkCount, " +
            "ragflowDocumentId, errorMessage, createTime, updateTime, syncTime " +
            "FROM kb_file_association WHERE kbId = #{kbId} AND userFileId = #{userFileId}")
    KbFileAssociation selectByKbIdAndUserFileId(@Param("kbId") String kbId, @Param("userFileId") String userFileId);

    @Select("SELECT associationId, kbId, userFileId, status, indexedTime, chunkCount, " +
            "ragflowDocumentId, errorMessage, createTime, updateTime, syncTime " +
            "FROM kb_file_association WHERE kbId = #{kbId}")
    List<KbFileAssociation> selectByKbId(@Param("kbId") String kbId);

    @Select("SELECT associationId, kbId, userFileId, status, indexedTime, chunkCount, " +
            "ragflowDocumentId, errorMessage, createTime, updateTime, syncTime " +
            "FROM kb_file_association WHERE userFileId = #{userFileId}")
    List<KbFileAssociation> selectByUserFileId(@Param("userFileId") String userFileId);
}
