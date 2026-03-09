package com.qiwenshare.file.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import javax.persistence.*;

@Data
@Table(name = "storage_quota")
@Entity
@TableName("storage_quota")
public class StorageQuota {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(columnDefinition = "bigint(20) comment '配额ID'")
    @TableId(type = IdType.AUTO)
    private Long quotaId;

    @Column(columnDefinition = "bigint(20) comment '用户ID'")
    private Long userId;

    @Column(columnDefinition = "bigint(20) comment '总配额(字节)'")
    private Long totalQuota;

    @Column(columnDefinition = "bigint(20) comment '已用配额(字节)'")
    private Long usedQuota;

    @Column(columnDefinition = "varchar(25) comment '创建时间'")
    private String createTime;

    @Column(columnDefinition = "varchar(25) comment '更新时间'")
    private String updateTime;
}
