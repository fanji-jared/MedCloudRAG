package com.qiwenshare.file.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import javax.persistence.*;

@Data
@Table(name = "file_sync_record")
@Entity
@TableName("file_sync_record")
public class FileSyncRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(columnDefinition = "bigint(20) comment '同步ID'")
    @TableId(value = "sync_id", type = IdType.AUTO)
    @TableField("sync_id")
    private Long syncId;

    @Column(columnDefinition = "varchar(20) comment '用户文件ID'")
    @TableField("user_file_id")
    private String userFileId;

    @Column(columnDefinition = "varchar(20) comment '物理文件ID'")
    @TableField("file_id")
    private String fileId;

    @Column(columnDefinition = "varchar(32) comment '知识库ID'")
    @TableField("kb_id")
    private String kbId;

    @Column(columnDefinition = "varchar(32) comment 'RAGFlow文件ID'")
    @TableField("ragflow_file_id")
    private String ragflowFileId;

    @Column(columnDefinition = "varchar(32) comment 'RAGFlow文档ID'")
    @TableField("ragflow_document_id")
    private String ragflowDocumentId;

    @Column(columnDefinition = "tinyint comment '同步状态(0-待同步,1-同步中,2-已同步,3-失败)'")
    @TableField("sync_status")
    private Integer syncStatus;

    @Column(columnDefinition = "varchar(25) comment '同步时间'")
    @TableField("sync_time")
    private String syncTime;

    @Column(columnDefinition = "varchar(500) comment '错误信息'")
    @TableField("error_message")
    private String errorMessage;

    @Column(columnDefinition = "varchar(25) comment '创建时间'")
    @TableField("create_time")
    private String createTime;

    @Column(columnDefinition = "varchar(25) comment '更新时间'")
    @TableField("update_time")
    private String updateTime;
}
