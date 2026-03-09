package com.qiwenshare.file.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qiwenshare.file.domain.FileMetadata;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface FileMetadataMapper extends BaseMapper<FileMetadata> {

    @Select("SELECT * FROM file_metadata WHERE user_file_id = #{userFileId}")
    FileMetadata selectByUserFileId(@Param("userFileId") String userFileId);

    @Select("SELECT fm.* FROM file_metadata fm " +
            "JOIN userfile uf ON fm.user_file_id = uf.userFileId " +
            "WHERE uf.userId = #{userId}")
    List<FileMetadata> selectByUserId(@Param("userId") String userId);

    @Select("SELECT * FROM file_metadata WHERE patient_id = #{patientId}")
    List<FileMetadata> selectByPatientId(@Param("patientId") String patientId);

    @Select("SELECT * FROM file_metadata WHERE doctor_id = #{doctorId}")
    List<FileMetadata> selectByDoctorId(@Param("doctorId") String doctorId);
}
