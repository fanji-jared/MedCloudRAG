package com.qiwenshare.file.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import javax.persistence.*;

@Data
@Table(name = "kb_permission")
@Entity
@TableName("kb_permission")
public class KbPermission {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(columnDefinition = "bigint(20) comment '权限ID'")
    @TableId(value = "permission_id", type = IdType.AUTO)
    @TableField("permission_id")
    private Long permissionId;

    @Column(columnDefinition = "varchar(32) comment '知识库ID'")
    @TableField("kb_id")
    private String kbId;

    @Column(columnDefinition = "varchar(20) comment '用户ID'")
    @TableField("user_id")
    private String userId;

    @Column(columnDefinition = "varchar(20) comment '权限(read/write/admin)'")
    private String permission;

    @Column(columnDefinition = "varchar(25) comment '创建时间'")
    @TableField("create_time")
    private String createTime;
}
