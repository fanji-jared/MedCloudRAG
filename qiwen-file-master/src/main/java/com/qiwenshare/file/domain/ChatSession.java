package com.qiwenshare.file.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("chat_session")
public class ChatSession {

    @TableId(value = "session_id", type = IdType.ASSIGN_UUID)
    private String sessionId;

    @TableField("user_id")
    private String userId;

    @TableField("kb_id")
    private String kbId;

    private String title;

    @TableField("message_count")
    private Integer messageCount;

    private Boolean pinned;

    @TableField("create_time")
    private String createTime;

    @TableField("update_time")
    private String updateTime;

    @TableField("ragflow_session_id")
    private String ragflowSessionId;
}
