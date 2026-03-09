package com.qiwenshare.file.domain;

import com.baomidou.mybatisplus.annotation.IdType;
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
    @TableId(type = IdType.ASSIGN_UUID)
    private String sessionId;

    @Column(columnDefinition = "varchar(20) comment '用户ID'")
    private String userId;

    @Column(columnDefinition = "varchar(32) comment '知识库ID'")
    private String kbId;

    @Column(columnDefinition = "varchar(200) comment '会话标题'")
    private String title;

    @Column(columnDefinition = "int comment '消息数量'")
    private Integer messageCount;

    @Column(columnDefinition = "tinyint comment '是否置顶'")
    private Boolean pinned;

    @Column(columnDefinition = "varchar(25) comment '创建时间'")
    private String createTime;

    @Column(columnDefinition = "varchar(25) comment '更新时间'")
    private String updateTime;
}
