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

    @Select("SELECT kb.* FROM knowledge_base kb " +
            "LEFT JOIN kb_permission kp ON kb.kb_id = kp.kb_id " +
            "WHERE kb.owner_id = #{userId} OR kp.user_id = #{userId} " +
            "ORDER BY kb.update_time DESC")
    List<KnowledgeBase> selectByUserId(@Param("userId") String userId);

    @Select("SELECT * FROM knowledge_base WHERE visibility = 'public' ORDER BY update_time DESC")
    List<KnowledgeBase> selectPublicKnowledgeBases();

    @Update("UPDATE knowledge_base SET file_count = file_count + #{delta} WHERE kb_id = #{kbId}")
    int updateFileCount(@Param("kbId") String kbId, @Param("delta") int delta);

    @Update("UPDATE knowledge_base SET total_size = total_size + #{delta} WHERE kb_id = #{kbId}")
    int updateTotalSize(@Param("kbId") String kbId, @Param("delta") long delta);
}
