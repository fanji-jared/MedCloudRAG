package com.qiwenshare.file.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("kb_permission")
public class KbPermission {

    @TableId(value = "permission_id", type = IdType.AUTO)
    private Long permissionId;

    @TableField("kb_id")
    private String kbId;

    @TableField("user_id")
    private String userId;

    @TableField("authorized_by")
    private String authorizedBy;

    @TableField("permission")
    private String permission;

    @TableField("expire_time")
    private Date expireTime;

    @TableField("remark")
    private String remark;

    @TableField("create_time")
    private String createTime;

    @TableField("update_time")
    private String updateTime;
}
