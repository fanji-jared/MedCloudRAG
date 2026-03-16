package com.qiwenshare.file.domain;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.qiwenshare.common.util.DateUtil;
import com.qiwenshare.file.io.QiwenFile;
import lombok.Data;

import javax.persistence.*;
import javax.validation.constraints.NotNull;

@Data
@Table(name = "userfile", uniqueConstraints = {
        @UniqueConstraint(name = "fileindex", columnNames = {"userId", "filePath", "fileName", "extendName", "deleteFlag", "isDir"})
})
@Entity
@TableName("userfile")
public class UserFile {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @TableId(value = "user_file_id", type = IdType.AUTO)
    @Column(nullable = false, columnDefinition = "varchar(20)")
    private String userFileId;

    @Column(columnDefinition = "bigint(20) comment '用户id'")
    @TableField("user_id")
    private String userId;

    @Column(columnDefinition="varchar(20) comment '文件id'")
    @TableField("file_id")
    private String fileId;

    @Column(columnDefinition="varchar(32) comment 'RAGFlow 文件 ID'")
    @TableField("ragflow_file_id")
    private String ragflowFileId;

    @Column(columnDefinition="varchar(32) comment 'RAGFlow 父文件夹 ID'")
    @TableField("ragflow_parent_id")
    private String ragflowParentId;

    @Column(columnDefinition="varchar(100) comment '文件名'")
    @TableField("file_name")
    private String fileName;

    @Column(columnDefinition="varchar(500) comment '文件路径'")
    @TableField("file_path")
    private String filePath;

    @Column(columnDefinition="varchar(100) NULL DEFAULT '' comment '扩展名'")
    @TableField("extend_name")
    private String extendName;

    @Column(columnDefinition="int(1) comment '是否是目录(0-否,1-是)'")
    @TableField("is_dir")
    private Integer isDir;

    @Column(columnDefinition="varchar(25) comment '修改时间'")
    @TableField("upload_time")
    private String uploadTime;

    @Column(columnDefinition="int(11) comment '删除标识(0-未删除，1-已删除)'")
    @TableField("delete_flag")
    private Integer deleteFlag;

    @Column(columnDefinition="varchar(25) comment '删除时间'")
    @TableField("delete_time")
    private String deleteTime;

    @Column(columnDefinition = "varchar(50) comment '删除批次号'")
    @TableField("delete_batch_num")
    private String deleteBatchNum;
    
    @Column(columnDefinition="varchar(30) comment '创建时间'")
    @TableField("create_time")
    private String createTime;
    
    @Column(columnDefinition="varchar(20) comment '创建用户id'")
    @TableField("create_user_id")
    private String createUserId;
    
    @Column(columnDefinition="varchar(30) comment '修改时间'")
    @TableField("modify_time")
    private String modifyTime;
    
    @Column(columnDefinition="varchar(20) comment '修改用户id'")
    @TableField("modify_user_id")
    private String modifyUserId;

    public UserFile() {};
    public UserFile(QiwenFile qiwenFile, String userId, String fileId) {
        this.userFileId = IdUtil.getSnowflakeNextIdStr();
        this.userId = userId;
        this.fileId = fileId;
        this.filePath = qiwenFile.getParent();
        this.fileName = qiwenFile.getNameNotExtend();
        this.extendName = qiwenFile.getExtendName();
        this.isDir = qiwenFile.isDirectory() ? 1 : 0;
        String currentTime = DateUtil.getCurrentTime();
        this.setUploadTime(currentTime);
        this.setCreateUserId(userId);
        this.setCreateTime(currentTime);
        this.deleteFlag = 0;
    }

    public boolean isDirectory() {
        return this.isDir == 1;
    }

    public boolean isFile() {
        return this.isDir == 0;
    }

}
