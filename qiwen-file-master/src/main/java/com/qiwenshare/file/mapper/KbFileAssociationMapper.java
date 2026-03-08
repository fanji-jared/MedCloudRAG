package com.qiwenshare.file.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qiwenshare.file.domain.KbFileAssociation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface KbFileAssociationMapper extends BaseMapper<KbFileAssociation> {

    @Select("SELECT * FROM kb_file_association WHERE kb_id = #{kbId} AND user_file_id = #{userFileId}")
    KbFileAssociation selectByKbIdAndUserFileId(String kbId, String userFileId);
}
