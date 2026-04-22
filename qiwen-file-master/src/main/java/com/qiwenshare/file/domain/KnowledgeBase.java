package com.qiwenshare.file.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@TableName("knowledge_base")
@JsonIgnoreProperties(ignoreUnknown = true)
public class KnowledgeBase {

    @TableId(value = "kb_id", type = IdType.ASSIGN_UUID)
    private String kbId;

    private String name;

    private String description;

    @TableField("owner_id")
    private String ownerId;

    private String visibility;

    private String status;

    @TableField(exist = false)
    private Integer fileCount;

    @TableField(exist = false)
    private Long totalSize;

    @TableField("parse_mode")
    private String parseMode;

    @TableField("embedding_model")
    private String embeddingModel;

    @TableField("llm_model")
    private String llmModel;

    @TableField("top_k")
    private Integer topK;

    @TableField("chunk_size")
    private Integer chunkSize;

    @TableField("prompt_template")
    private String promptTemplate;

    @TableField("ragflow_dataset_id")
    private String ragflowDatasetId;

    @TableField("ragflow_chat_id")
    private String ragflowChatId;

    @TableField("chat_config")
    private String chatConfig;

    @TableField("parser_config")
    private String parserConfig;

    @TableField("language")
    private String language;

    @TableField("create_time")
    private String createTime;

    @TableField("update_time")
    private String updateTime;

    @TableField(exist = false)
    private String ownerName;

    @TableField(exist = false)
    private Integer isAuthorized;

    @TableField(exist = false)
    private String permission;

    @TableField(exist = false)
    private String authorizerName;
}
