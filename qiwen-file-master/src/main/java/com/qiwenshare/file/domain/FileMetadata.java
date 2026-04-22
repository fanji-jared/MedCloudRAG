package com.qiwenshare.file.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("file_metadata")
public class FileMetadata {

    @TableId(value = "metadata_id", type = IdType.AUTO)
    private Long metadataId;

    @TableField("user_file_id")
    private String userFileId;

    @TableField("patient_id")
    private String patientId;

    @TableField("patient_name")
    private String patientName;

    @TableField("doctor_id")
    private String doctorId;

    @TableField("doctor_name")
    private String doctorName;

    @TableField("diagnosis")
    private String diagnosis;

    @TableField("visit_date")
    private String visitDate;

    @TableField("department")
    private String department;

    @TableField("visit_type")
    private String visitType;

    @TableField("note")
    private String note;

    @TableField("file_summary")
    private String fileSummary;

    @TableField("suggested_name")
    private String suggestedName;

    @TableField("file_category")
    private String fileCategory;

    @TableField("extra_fields")
    private String extraFields;

    @TableField("create_time")
    private String createTime;

    @TableField("update_time")
    private String updateTime;
}
