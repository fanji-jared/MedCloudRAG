package com.qiwenshare.file.domain;

import com.baomidou.mybatisplus.annotation.IdType;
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
    @TableId(type = IdType.ASSIGN_UUID)
    private String kbId;

    @Column(columnDefinition = "varchar(100) comment '知识库名称'")
    private String name;

    @Column(columnDefinition = "varchar(500) comment '描述'")
    private String description;

    @Column(columnDefinition = "varchar(20) comment '所有者ID'")
    private String ownerId;

    @Column(columnDefinition = "varchar(20) comment '可见性(private/shared/public)'")
    private String visibility;

    @Column(columnDefinition = "varchar(20) comment '状态(ready/processing/failed)'")
    private String status;

    @Column(columnDefinition = "int comment '文件数量'")
    private Integer fileCount;

    @Column(columnDefinition = "int comment '文档数量'")
    private Integer documentCount;

    @Column(columnDefinition = "bigint comment '总大小(字节)'")
    private Long totalSize;

    @Column(columnDefinition = "varchar(100) comment '嵌入模型'")
    private String embeddingModel;

    @Column(columnDefinition = "varchar(100) comment '大语言模型'")
    private String llmModel;

    @Column(columnDefinition = "int comment 'Top-K参数'")
    private Integer topK;

    @Column(columnDefinition = "int comment '分块大小'")
    private Integer chunkSize;

    @Column(columnDefinition = "int comment '分块重叠'")
    private Integer chunkOverlap;

    @Column(columnDefinition = "varchar(32) comment 'RAGFlow数据集ID'")
    private String ragflowDatasetId;

    @Column(columnDefinition = "varchar(25) comment '创建时间'")
    private String createTime;

    @Column(columnDefinition = "varchar(25) comment '更新时间'")
    private String updateTime;
}
