package com.qiwenshare.file.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import javax.persistence.*;

@Data
@Table(name = "file_metadata")
@Entity
@TableName("file_metadata")
public class FileMetadata {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(columnDefinition = "bigint(20) comment '元数据ID'")
    @TableId(value = "metadata_id", type = IdType.AUTO)
    @TableField("metadata_id")
    private Long metadataId;

    @Column(columnDefinition = "varchar(20) comment '用户文件ID'")
    @TableField("user_file_id")
    private String userFileId;

    @Column(columnDefinition = "varchar(50) comment '患者ID'")
    @TableField("patient_id")
    private String patientId;

    @Column(columnDefinition = "varchar(50) comment '患者姓名'")
    @TableField("patient_name")
    private String patientName;

    @Column(columnDefinition = "varchar(50) comment '医生ID'")
    @TableField("doctor_id")
    private String doctorId;

    @Column(columnDefinition = "varchar(50) comment '医生姓名'")
    @TableField("doctor_name")
    private String doctorName;

    @Column(columnDefinition = "varchar(500) comment '诊断结果'")
    private String diagnosis;

    @Column(columnDefinition = "varchar(25) comment '就诊日期'")
    @TableField("visit_date")
    private String visitDate;

    @Column(columnDefinition = "varchar(100) comment '科室'")
    private String department;

    @Column(columnDefinition = "varchar(50) comment '就诊类型'")
    @TableField("visit_type")
    private String visitType;

    @Column(columnDefinition = "text comment '备注'")
    private String note;

    @Column(columnDefinition = "text comment '文件摘要(AI生成)'")
    @TableField("file_summary")
    private String fileSummary;

    @Column(columnDefinition = "varchar(255) comment '建议文件名(AI生成)'")
    @TableField("suggested_name")
    private String suggestedName;

    @Column(columnDefinition = "varchar(50) comment '文件分类'")
    @TableField("file_category")
    private String fileCategory;

    @Column(columnDefinition = "varchar(25) comment '创建时间'")
    @TableField("create_time")
    private String createTime;

    @Column(columnDefinition = "varchar(25) comment '更新时间'")
    @TableField("update_time")
    private String updateTime;
}
