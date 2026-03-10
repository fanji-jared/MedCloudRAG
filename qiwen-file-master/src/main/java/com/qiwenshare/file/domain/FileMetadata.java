package com.qiwenshare.file.domain;

import com.baomidou.mybatisplus.annotation.IdType;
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
    @TableId(type = IdType.AUTO)
    private Long metadataId;

    @Column(columnDefinition = "varchar(20) comment '用户文件ID'")
    private String userFileId;

    @Column(columnDefinition = "varchar(50) comment '患者ID'")
    private String patientId;

    @Column(columnDefinition = "varchar(50) comment '患者姓名'")
    private String patientName;

    @Column(columnDefinition = "varchar(50) comment '医生ID'")
    private String doctorId;

    @Column(columnDefinition = "varchar(50) comment '医生姓名'")
    private String doctorName;

    @Column(columnDefinition = "varchar(500) comment '诊断结果'")
    private String diagnosis;

    @Column(columnDefinition = "varchar(25) comment '就诊日期'")
    private String visitDate;

    @Column(columnDefinition = "varchar(100) comment '科室'")
    private String department;

    @Column(columnDefinition = "varchar(50) comment '就诊类型'")
    private String visitType;

    @Column(columnDefinition = "text comment '备注'")
    private String note;

    @Column(columnDefinition = "text comment '文件摘要(AI生成)'")
    private String fileSummary;

    @Column(columnDefinition = "varchar(255) comment '建议文件名(AI生成)'")
    private String suggestedName;

    @Column(columnDefinition = "varchar(50) comment '文件分类'")
    private String fileCategory;

    @Column(columnDefinition = "varchar(25) comment '创建时间'")
    private String createTime;

    @Column(columnDefinition = "varchar(25) comment '更新时间'")
    private String updateTime;
}
