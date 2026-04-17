package com.qiwenshare.file.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("operation_log")
public class OperationLogBean {
    @TableId(type = IdType.AUTO)
    private Long logId;

    private String userId;
    private String username;
    private String operation;
    private String operationType;
    private String module;
    private String targetId;
    private String targetName;
    private String details;
    private String status;
    private String ipAddress;
    private String userAgent;
    private Integer duration;
    private String errorMessage;
    private String createTime;
    private String requestUri;
    private String requestMethod;
}
