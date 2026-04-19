package com.qiwenshare.file.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qiwenshare.file.domain.KbFileAssociation;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface KbFileAssociationMapper extends BaseMapper<KbFileAssociation> {

    @Select("SELECT association_id AS associationId, kb_id AS kbId, user_file_id AS userFileId, status, indexed_time AS indexedTime, chunk_count AS chunkCount, " +
            "ragflow_document_id AS ragflowDocumentId, error_message AS errorMessage, create_time AS createTime, update_time AS updateTime, sync_time AS syncTime " +
            "FROM kb_file_association WHERE kb_id = #{kbId} AND user_file_id = #{userFileId}")
    KbFileAssociation selectByKbIdAndUserFileId(@Param("kbId") String kbId, @Param("userFileId") String userFileId);

    @Select("SELECT association_id AS associationId, kb_id AS kbId, user_file_id AS userFileId, status, indexed_time AS indexedTime, chunk_count AS chunkCount, " +
            "ragflow_document_id AS ragflowDocumentId, error_message AS errorMessage, create_time AS createTime, update_time AS updateTime, sync_time AS syncTime " +
            "FROM kb_file_association WHERE kb_id = #{kbId}")
    List<KbFileAssociation> selectByKbId(@Param("kbId") String kbId);

    @Select("SELECT association_id AS associationId, kb_id AS kbId, user_file_id AS userFileId, status, indexed_time AS indexedTime, chunk_count AS chunkCount, " +
            "ragflow_document_id AS ragflowDocumentId, error_message AS errorMessage, create_time AS createTime, update_time AS updateTime, sync_time AS syncTime " +
            "FROM kb_file_association WHERE user_file_id = #{userFileId}")
    List<KbFileAssociation> selectByUserFileId(@Param("userFileId") String userFileId);

    @Select("SELECT association_id AS associationId, kb_id AS kbId, user_file_id AS userFileId, status, indexed_time AS indexedTime, chunk_count AS chunkCount, " +
            "ragflow_document_id AS ragflowDocumentId, error_message AS errorMessage, create_time AS createTime, update_time AS updateTime, sync_time AS syncTime " +
            "FROM kb_file_association WHERE ragflow_document_id = #{ragflowDocumentId}")
    KbFileAssociation selectByRagflowDocumentId(@Param("ragflowDocumentId") String ragflowDocumentId);

    @Delete("DELETE FROM kb_file_association WHERE kb_id = #{kbId}")
    int deleteByKbId(@Param("kbId") String kbId);
}
