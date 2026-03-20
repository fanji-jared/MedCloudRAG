package com.qiwenshare.file.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("kb_file_association")
public class KbFileAssociation {

    @TableId(value = "association_id", type = IdType.AUTO)
    private Long associationId;

    @TableField("kb_id")
    private String kbId;

    @TableField("user_file_id")
    private String userFileId;

    private String status;

    @TableField("indexed_time")
    private String indexedTime;

    @TableField("chunk_count")
    private Integer chunkCount;

    @TableField("ragflow_document_id")
    private String ragflowDocumentId;

    @TableField("error_message")
    private String errorMessage;

    @TableField("create_time")
    private String createTime;

    @TableField("update_time")
    private String updateTime;
    
    @TableField("sync_time")
    private String syncTime;

    @TableField("enabled")
    private Boolean enabled;

    @TableField("progress")
    private Integer progress;
    
    @TableField(exist = false)
    private String fileName;
    
    @TableField(exist = false)
    private String fileSize;

    @TableField(exist = false)
    private String sizeFormat;

    @TableField(exist = false)
    private String extendName;
}
