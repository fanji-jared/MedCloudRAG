package com.qiwenshare.file.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import javax.persistence.*;

@Data
@Table(name = "file_summary")
@Entity
@TableName("file_summary")
public class FileSummary {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(columnDefinition = "bigint(20) comment '摘要ID'")
    @TableId(type = IdType.AUTO)
    private Long summaryId;

    @Column(columnDefinition = "varchar(20) comment '用户文件ID'")
    private String userFileId;

    @Column(columnDefinition = "text comment '文件摘要'")
    private String summary;

    @Column(columnDefinition = "varchar(500) comment '关键词(JSON数组)'")
    private String keywords;

    @Column(columnDefinition = "varchar(100) comment '使用的模型'")
    private String modelUsed;

    @Column(columnDefinition = "varchar(25) comment '生成时间'")
    private String generateTime;

    @Column(columnDefinition = "varchar(25) comment '更新时间'")
    private String updateTime;
}
