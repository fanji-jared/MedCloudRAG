package com.qiwenshare.file.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Date;

@Data
public class KbPermissionDTO {

    private Long permissionId;

    private String kbId;

    private String userId;

    private String userName;

    private String authorizedBy;

    private String authorizerName;

    private String permission;

    private String permissionName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date expireTime;

    @JsonProperty("isExpired")
    private Boolean expired;

    @JsonProperty("isPermanent")
    private Boolean permanent;

    private String remark;

    private String createTime;

    private String updateTime;
}
