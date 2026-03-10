package com.qiwenshare.file.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import javax.persistence.*;

@Data
@Table(name = "knowledge_base")
@Entity
@TableName("knowledge_base")
public class KnowledgeBase {

    @Id
    @Column(columnDefinition = "varchar(32) comment '知识库ID'")
    @TableId(value = "kb_id", type = IdType.ASSIGN_UUID)
    @TableField("kb_id")
    private String kbId;

    @Column(columnDefinition = "varchar(100) comment '知识库名称'")
    private String name;

    @Column(columnDefinition = "varchar(500) comment '描述'")
    private String description;

    @Column(columnDefinition = "varchar(20) comment '所有者ID'")
    @TableField("owner_id")
    private String ownerId;

    @Column(columnDefinition = "varchar(20) comment '可见性(private/shared/public)'")
    private String visibility;

    @Column(columnDefinition = "varchar(20) comment '状态(ready/processing/failed)'")
    private String status;

    @Column(columnDefinition = "int comment '文件数量'")
    @TableField("file_count")
    private Integer fileCount;

    @Column(columnDefinition = "int comment '文档数量'")
    @TableField("document_count")
    private Integer documentCount;

    @Column(columnDefinition = "bigint comment '总大小(字节)'")
    @TableField("total_size")
    private Long totalSize;

    @Column(columnDefinition = "varchar(100) comment '嵌入模型'")
    @TableField("embedding_model")
    private String embeddingModel;

    @Column(columnDefinition = "varchar(100) comment '大语言模型'")
    @TableField("llm_model")
    private String llmModel;

    @Column(columnDefinition = "int comment 'Top-K参数'")
    private Integer topK;

    @Column(columnDefinition = "int comment '分块大小'")
    @TableField("chunk_size")
    private Integer chunkSize;

    @Column(columnDefinition = "int comment '分块重叠'")
    @TableField("chunk_overlap")
    private Integer chunkOverlap;

    @Column(columnDefinition = "varchar(32) comment 'RAGFlow数据集ID'")
    @TableField("ragflow_dataset_id")
    private String ragflowDatasetId;

    @Column(columnDefinition = "varchar(25) comment '创建时间'")
    @TableField("create_time")
    private String createTime;

    @Column(columnDefinition = "varchar(25) comment '更新时间'")
    @TableField("update_time")
    private String updateTime;
}
