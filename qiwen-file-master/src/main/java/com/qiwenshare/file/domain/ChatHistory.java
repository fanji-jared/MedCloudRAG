package com.qiwenshare.file.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;

@Data
@Table(name = "chat_history")
@Entity
@TableName("chat_history")
public class ChatHistory {

    @Id
    @Column(columnDefinition = "varchar(32) comment '聊天ID'")
    @TableId(value = "chat_id", type = IdType.ASSIGN_UUID)
    @TableField("chat_id")
    private String chatId;

    @Column(columnDefinition = "varchar(32) comment '会话ID'")
    @TableField("session_id")
    private String sessionId;

    @Column(columnDefinition = "varchar(20) comment '用户ID'")
    @TableField("user_id")
    private String userId;

    @Column(columnDefinition = "varchar(32) comment '知识库ID'")
    @TableField("kb_id")
    private String kbId;

    @Column(columnDefinition = "text comment '用户问题'")
    private String question;

    @Column(columnDefinition = "text comment 'AI回答'")
    private String answer;

    @Column(columnDefinition = "text comment '引用来源(JSON)'")
    private String sources;

    @Column(columnDefinition = "int comment '评分'")
    private Integer rating;

    @Column(columnDefinition = "tinyint comment '是否有帮助'")
    private Boolean helpful;

    @Column(columnDefinition = "varchar(100) comment '使用的模型'")
    @TableField("model_used")
    private String modelUsed;

    @Column(columnDefinition = "decimal(10,2) comment '响应时间'")
    @TableField("response_time")
    private BigDecimal responseTime;

    @Column(columnDefinition = "varchar(25) comment '创建时间'")
    @TableField("create_time")
    private String createTime;
}
