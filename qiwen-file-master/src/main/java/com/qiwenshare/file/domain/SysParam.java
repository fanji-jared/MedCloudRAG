package com.qiwenshare.file.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import javax.persistence.*;

@Data
@Table(name = "sysparam")
@Entity
@TableName("sysparam")
public class SysParam {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "bigint(20)")
    @TableId(value = "sysParamId", type = IdType.AUTO)
    private Long sysParamId;
    @Column(columnDefinition = "varchar(50)")
    @TableField("groupName")
    private String groupName;
    @Column(columnDefinition = "varchar(50)")
    @TableField("sysParamKey")
    private String sysParamKey;
    @Column(columnDefinition = "varchar(50)")
    @TableField("sysParamValue")
    private String sysParamValue;
    @Column(columnDefinition = "varchar(50)")
    @TableField("sysParamDesc")
    private String sysParamDesc;
}
