package com.qiwenshare.file.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qiwenshare.file.domain.FileSyncRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface FileSyncRecordMapper extends BaseMapper<FileSyncRecord> {

    @Select("SELECT * FROM file_sync_record WHERE user_file_id = #{userFileId}")
    FileSyncRecord selectByUserFileId(@Param("userFileId") String userFileId);

    @Select("SELECT * FROM file_sync_record WHERE kb_id = #{kbId} AND user_file_id = #{userFileId}")
    FileSyncRecord selectByKbIdAndUserFileId(@Param("kbId") String kbId, @Param("userFileId") String userFileId);
}
