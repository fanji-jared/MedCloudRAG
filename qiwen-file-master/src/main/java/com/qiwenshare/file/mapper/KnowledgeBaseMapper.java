package com.qiwenshare.file.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qiwenshare.file.domain.KnowledgeBase;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface KnowledgeBaseMapper extends BaseMapper<KnowledgeBase> {

    @Select("SELECT kb.kb_id as kbId, kb.name, kb.description, kb.owner_id as ownerId, u.username as ownerName, kb.visibility, kb.status, " +
            "kb.file_count as fileCount, kb.document_count as documentCount, kb.total_size as totalSize, " +
            "kb.parse_mode as parseMode, kb.embedding_model as embeddingModel, kb.llm_model as llmModel, " +
            "kb.top_k as topK, kb.chunk_size as chunkSize, kb.chunk_overlap as chunkOverlap, " +
            "kb.ragflow_dataset_id as ragflowDatasetId, kb.create_time as createTime, kb.update_time as updateTime " +
            "FROM knowledge_base kb " +
            "LEFT JOIN kb_permission kp ON kb.kb_id = kp.kb_id " +
            "LEFT JOIN user u ON kb.owner_id COLLATE utf8mb4_general_ci = u.userId " +
            "WHERE kb.owner_id = #{userId} OR kp.user_id = #{userId} " +
            "ORDER BY kb.update_time DESC")
    List<KnowledgeBase> selectByUserId(@Param("userId") String userId);

    @Select("SELECT kb_id as kbId, name, description, owner_id as ownerId, visibility, status, " +
            "file_count as fileCount, document_count as documentCount, total_size as totalSize, " +
            "parse_mode as parseMode, embedding_model as embeddingModel, llm_model as llmModel, " +
            "top_k as topK, chunk_size as chunkSize, chunk_overlap as chunkOverlap, " +
            "ragflow_dataset_id as ragflowDatasetId, create_time as createTime, update_time as updateTime " +
            "FROM knowledge_base WHERE visibility = 'public' ORDER BY update_time DESC")
    List<KnowledgeBase> selectPublicKnowledgeBases();

    @Update("UPDATE knowledge_base SET file_count = file_count + #{delta} WHERE kb_id = #{kbId}")
    int updateFileCount(@Param("kbId") String kbId, @Param("delta") int delta);

    @Update("UPDATE knowledge_base SET total_size = total_size + #{delta} WHERE kb_id = #{kbId}")
    int updateTotalSize(@Param("kbId") String kbId, @Param("delta") long delta);
}
