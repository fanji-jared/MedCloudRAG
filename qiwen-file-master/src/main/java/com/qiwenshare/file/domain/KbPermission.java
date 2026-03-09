package com.qiwenshare.file.domain;

import com.baomidou.mybatisplus.annotation.IdType;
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
    @TableId(type = IdType.AUTO)
    private Long permissionId;

    @Column(columnDefinition = "varchar(32) comment '知识库ID'")
    private String kbId;

    @Column(columnDefinition = "varchar(20) comment '用户ID'")
    private String userId;

    @Column(columnDefinition = "varchar(20) comment '权限(read/write/admin)'")
    private String permission;

    @Column(columnDefinition = "varchar(25) comment '创建时间'")
    private String createTime;
}
