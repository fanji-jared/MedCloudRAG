package com.qiwenshare.file.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qiwenshare.file.domain.KnowledgeBase;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface KnowledgeBaseMapper extends BaseMapper<KnowledgeBase> {

    @Select("SELECT DISTINCT kb.kb_id as kbId, kb.name, kb.description, kb.owner_id as ownerId, " +
            "COALESCE(u.realName, u.username) as ownerName, " +
            "kb.visibility, kb.status, " +
            "(SELECT COUNT(*) FROM kb_file_association kfa WHERE kfa.kb_id = kb.kb_id AND (kfa.enabled = 1 OR kfa.enabled IS NULL)) as fileCount, " +
            "(SELECT COALESCE(SUM(f.file_size), 0) FROM kb_file_association kfa " +
            "JOIN userfile uf ON kfa.user_file_id = uf.user_file_id " +
            "JOIN file f ON uf.file_id = f.file_id " +
            "WHERE kfa.kb_id = kb.kb_id AND (kfa.enabled = 1 OR kfa.enabled IS NULL)) as totalSize, " +
            "kb.parse_mode as parseMode, kb.embedding_model as embeddingModel, kb.llm_model as llmModel, " +
            "kb.top_k as topK, kb.chunk_size as chunkSize, kb.prompt_template as promptTemplate, " +
            "kb.ragflow_dataset_id as ragflowDatasetId, kb.ragflow_chat_id as ragflowChatId, kb.create_time as createTime, kb.update_time as updateTime, " +
            "CASE WHEN kb.owner_id = #{userId} THEN 0 ELSE 1 END as isAuthorized, " +
            "kp.permission, COALESCE(au.realName, au.username) as authorizerName " +
            "FROM knowledge_base kb " +
            "LEFT JOIN user u ON kb.owner_id = u.userId " +
            "LEFT JOIN kb_permission kp ON kb.kb_id = kp.kb_id AND kp.user_id = #{userId} " +
            "LEFT JOIN user au ON kp.authorized_by = au.userId " +
            "WHERE (kb.status IS NULL OR kb.status != 'disabled') AND (kb.owner_id = #{userId} OR (kp.user_id = #{userId} AND (kp.expire_time IS NULL OR kp.expire_time > NOW()))) " +
            "ORDER BY kb.update_time DESC")
    List<KnowledgeBase> selectByUserId(@Param("userId") String userId);

    @Select("SELECT kb.kb_id as kbId, kb.name, kb.description, kb.owner_id as ownerId, " +
            "COALESCE(u.realName, u.username) as ownerName, " +
            "kb.visibility, kb.status, " +
            "(SELECT COUNT(*) FROM kb_file_association kfa WHERE kfa.kb_id = kb.kb_id AND (kfa.enabled = 1 OR kfa.enabled IS NULL)) as fileCount, " +
            "(SELECT COALESCE(SUM(f.file_size), 0) FROM kb_file_association kfa " +
            "JOIN userfile uf ON kfa.user_file_id = uf.user_file_id " +
            "JOIN file f ON uf.file_id = f.file_id " +
            "WHERE kfa.kb_id = kb.kb_id AND (kfa.enabled = 1 OR kfa.enabled IS NULL)) as totalSize, " +
            "kb.parse_mode as parseMode, kb.embedding_model as embeddingModel, kb.llm_model as llmModel, " +
            "kb.top_k as topK, kb.chunk_size as chunkSize, kb.prompt_template as promptTemplate, " +
            "kb.ragflow_dataset_id as ragflowDatasetId, kb.ragflow_chat_id as ragflowChatId, kb.create_time as createTime, kb.update_time as updateTime " +
            "FROM knowledge_base kb " +
            "LEFT JOIN user u ON kb.owner_id = u.userId " +
            "WHERE kb.visibility = 'public' AND (kb.status IS NULL OR kb.status != 'disabled') ORDER BY kb.update_time DESC")
    List<KnowledgeBase> selectPublicKnowledgeBases();
}
