package com.qiwenshare.file.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qiwenshare.file.domain.FileSummary;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface FileSummaryMapper extends BaseMapper<FileSummary> {

    @Select("SELECT * FROM file_summary WHERE user_file_id = #{userFileId}")
    FileSummary selectByUserFileId(@Param("userFileId") String userFileId);
}
