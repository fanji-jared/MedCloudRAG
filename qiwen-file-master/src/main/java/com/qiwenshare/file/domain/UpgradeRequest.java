package com.qiwenshare.file.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("upgrade_request")
public class UpgradeRequest {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String userId;

    private Long currentQuota;

    private Integer targetSizeGB;

    private String reason;

    private String status;

    private String requestTime;

    private String processTime;

    private String processRemark;
}
