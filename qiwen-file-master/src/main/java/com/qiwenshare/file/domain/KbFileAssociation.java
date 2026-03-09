package com.qiwenshare.file.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import javax.persistence.*;

@Data
@Table(name = "kb_file_association")
@Entity
@TableName("kb_file_association")
public class KbFileAssociation {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @TableId(type = IdType.AUTO)
    @Column(columnDefinition = "bigint(20)")
    private Long associationId;

    @Column(columnDefinition = "varchar(32) comment '知识库ID'")
    private String kbId;

    @Column(columnDefinition = "varchar(20) comment '用户文件ID'")
    private String userFileId;

    @Column(columnDefinition = "varchar(20) comment '索引状态(pending/indexing/indexed/failed)'")
    private String status;

    @Column(columnDefinition = "varchar(25) comment '索引时间'")
    private String indexedTime;

    @Column(columnDefinition = "int comment '分块数量'")
    private Integer chunkCount;

    @Column(columnDefinition = "varchar(32) comment 'RAGFlow文档ID'")
    private String ragflowDocumentId;

    @Column(columnDefinition = "varchar(500) comment '错误信息'")
    private String errorMessage;

    @Column(columnDefinition = "varchar(25) comment '创建时间'")
    private String createTime;

    @Column(columnDefinition = "varchar(25) comment '更新时间'")
    private String updateTime;
    
    @Column(columnDefinition = "varchar(25) comment '同步时间'")
    private String syncTime;
}
