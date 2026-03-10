package com.qiwenshare.file.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import javax.persistence.*;

@Data
@Table(name = "model_config")
@Entity
@TableName("model_config")
public class ModelConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(columnDefinition = "bigint(20) comment '配置ID'")
    @TableId(value = "config_id", type = IdType.AUTO)
    @TableField("config_id")
    private Long configId;

    @Column(columnDefinition = "varchar(50) comment '模型类型'")
    @TableField("model_type")
    private String modelType;

    @Column(columnDefinition = "varchar(50) comment '提供商'")
    private String provider;

    @Column(columnDefinition = "varchar(100) comment '模型名称'")
    @TableField("model_name")
    private String modelName;

    @Column(columnDefinition = "varchar(200) comment 'API密钥'")
    @TableField("api_key")
    private String apiKey;

    @Column(columnDefinition = "varchar(200) comment 'API地址'")
    @TableField("api_url")
    private String apiUrl;

    @Column(columnDefinition = "text comment '其他配置(JSON)'")
    @TableField("config_json")
    private String configJson;

    @Column(columnDefinition = "tinyint comment '是否默认'")
    @TableField("is_default")
    private Boolean isDefault;

    @Column(columnDefinition = "varchar(20) comment '状态'")
    private String status;

    @Column(columnDefinition = "varchar(25) comment '创建时间'")
    @TableField("create_time")
    private String createTime;

    @Column(columnDefinition = "varchar(25) comment '更新时间'")
    @TableField("update_time")
    private String updateTime;
}
