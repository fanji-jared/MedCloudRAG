package com.qiwenshare.file.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import javax.persistence.*;

@Data
@Table(name = "chat_session")
@Entity
@TableName("chat_session")
public class ChatSession {

    @Id
    @Column(columnDefinition = "varchar(32) comment '会话ID'")
    @TableId(value = "session_id", type = IdType.ASSIGN_UUID)
    @TableField("session_id")
    private String sessionId;

    @Column(columnDefinition = "varchar(20) comment '用户ID'")
    @TableField("user_id")
    private String userId;

    @Column(columnDefinition = "varchar(32) comment '知识库ID'")
    @TableField("kb_id")
    private String kbId;

    @Column(columnDefinition = "varchar(200) comment '会话标题'")
    private String title;

    @Column(columnDefinition = "int comment '消息数量'")
    @TableField("message_count")
    private Integer messageCount;

    @Column(columnDefinition = "tinyint comment '是否置顶'")
    private Boolean pinned;

    @Column(columnDefinition = "varchar(25) comment '创建时间'")
    @TableField("create_time")
    private String createTime;

    @Column(columnDefinition = "varchar(25) comment '更新时间'")
    @TableField("update_time")
    private String updateTime;
}
