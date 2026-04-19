package com.qiwenshare.file.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("operation_log")
public class OperationLogBean {
    @TableId(value = "log_id", type = IdType.AUTO)
    private Long logId;

    @TableField("user_id")
    private String userId;
    private String username;
    private String operation;

    @TableField("operation_type")
    private String operationType;
    private String module;

    @TableField("target_id")
    private String targetId;

    @TableField("target_name")
    private String targetName;
    private String details;
    private String status;

    @TableField("ip_address")
    private String ipAddress;

    @TableField("user_agent")
    private String userAgent;
    private Integer duration;

    @TableField("error_message")
    private String errorMessage;

    @TableField("create_time")
    private String createTime;

    @TableField("request_uri")
    private String requestUri;

    @TableField("request_method")
    private String requestMethod;
}
