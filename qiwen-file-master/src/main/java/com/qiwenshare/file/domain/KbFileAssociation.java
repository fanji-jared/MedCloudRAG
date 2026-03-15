package com.qiwenshare.file.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("kb_file_association")
public class KbFileAssociation {

    @TableId(value = "associationId", type = IdType.AUTO)
    private Long associationId;

    @TableField("kbId")
    private String kbId;

    @TableField("userFileId")
    private String userFileId;

    private String status;

    @TableField("indexedTime")
    private String indexedTime;

    @TableField("chunkCount")
    private Integer chunkCount;

    @TableField("ragflowDocumentId")
    private String ragflowDocumentId;

    @TableField("errorMessage")
    private String errorMessage;

    @TableField("createTime")
    private String createTime;

    @TableField("updateTime")
    private String updateTime;
    
    @TableField("syncTime")
    private String syncTime;
    
    @TableField(exist = false)
    private String fileName;
    
    @TableField(exist = false)
    private String fileSize;
}
