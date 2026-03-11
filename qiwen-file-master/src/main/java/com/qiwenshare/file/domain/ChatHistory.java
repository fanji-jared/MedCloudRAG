package com.qiwenshare.file.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("chat_history")
public class ChatHistory {

    @TableId(value = "chat_id", type = IdType.ASSIGN_UUID)
    private String chatId;

    @TableField("session_id")
    private String sessionId;

    @TableField("user_id")
    private String userId;

    @TableField("kb_id")
    private String kbId;

    private String question;

    private String answer;

    private String sources;

    private Integer rating;

    private Boolean helpful;

    @TableField("model_used")
    private String modelUsed;

    @TableField("response_time")
    private BigDecimal responseTime;

    @TableField("create_time")
    private String createTime;
}
