package com.qiwenshare.file.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qiwenshare.file.domain.FileMetadata;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface FileMetadataMapper extends BaseMapper<FileMetadata> {

    @Select("SELECT metadata_id AS metadataId, user_file_id AS userFileId, patient_id AS patientId, " +
            "patient_name AS patientName, doctor_id AS doctorId, doctor_name AS doctorName, " +
            "diagnosis, visit_date AS visitDate, department, visit_type AS visitType, note, " +
            "file_summary AS fileSummary, suggested_name AS suggestedName, file_category AS fileCategory, " +
            "extra_fields AS extraFields, create_time AS createTime, update_time AS updateTime " +
            "FROM file_metadata WHERE user_file_id = #{userFileId}")
    FileMetadata selectByUserFileId(@Param("userFileId") String userFileId);

    @Select("SELECT fm.metadata_id AS metadataId, fm.user_file_id AS userFileId, fm.patient_id AS patientId, " +
            "fm.patient_name AS patientName, fm.doctor_id AS doctorId, fm.doctor_name AS doctorName, " +
            "fm.diagnosis, fm.visit_date AS visitDate, fm.department, fm.visit_type AS visitType, fm.note, " +
            "fm.file_summary AS fileSummary, fm.suggested_name AS suggestedName, fm.file_category AS fileCategory, " +
            "fm.extra_fields AS extraFields, fm.create_time AS createTime, fm.update_time AS updateTime " +
            "FROM file_metadata fm " +
            "JOIN userfile uf ON fm.user_file_id = uf.userFileId " +
            "WHERE uf.userId = #{userId}")
    List<FileMetadata> selectByUserId(@Param("userId") String userId);

    @Select("SELECT metadata_id AS metadataId, user_file_id AS userFileId, patient_id AS patientId, " +
            "patient_name AS patientName, doctor_id AS doctorId, doctor_name AS doctorName, " +
            "diagnosis, visit_date AS visitDate, department, visit_type AS visitType, note, " +
            "file_summary AS fileSummary, suggested_name AS suggestedName, file_category AS fileCategory, " +
            "extra_fields AS extraFields, create_time AS createTime, update_time AS updateTime " +
            "FROM file_metadata WHERE patient_id = #{patientId}")
    List<FileMetadata> selectByPatientId(@Param("patientId") String patientId);

    @Select("SELECT metadata_id AS metadataId, user_file_id AS userFileId, patient_id AS patientId, " +
            "patient_name AS patientName, doctor_id AS doctorId, doctor_name AS doctorName, " +
            "diagnosis, visit_date AS visitDate, department, visit_type AS visitType, note, " +
            "file_summary AS fileSummary, suggested_name AS suggestedName, file_category AS fileCategory, " +
            "extra_fields AS extraFields, create_time AS createTime, update_time AS updateTime " +
            "FROM file_metadata WHERE doctor_id = #{doctorId}")
    List<FileMetadata> selectByDoctorId(@Param("doctorId") String doctorId);
}
