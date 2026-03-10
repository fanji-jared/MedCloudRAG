package com.qiwenshare.file.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import javax.persistence.*;

@Data
@Table(name = "system_config")
@Entity
@TableName("system_config")
public class SystemConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(columnDefinition = "bigint(20) comment '配置ID'")
    @TableId(value = "config_id", type = IdType.AUTO)
    @TableField("config_id")
    private Long configId;

    @Column(columnDefinition = "varchar(50) comment '配置分组'")
    @TableField("config_group")
    private String configGroup;

    @Column(columnDefinition = "varchar(100) comment '配置键'")
    @TableField("config_key")
    private String configKey;

    @Column(columnDefinition = "text comment '配置值'")
    @TableField("config_value")
    private String configValue;

    @Column(columnDefinition = "varchar(500) comment '配置描述'")
    @TableField("config_desc")
    private String configDesc;

    @Column(columnDefinition = "varchar(25) comment '创建时间'")
    @TableField("create_time")
    private String createTime;

    @Column(columnDefinition = "varchar(25) comment '更新时间'")
    @TableField("update_time")
    private String updateTime;
}
