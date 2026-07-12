package com.pms.mold.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("pms_mold_lifecycle_log")
public class MoldLifecycleLog {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long moldId;
    private Integer fromStage;
    private Integer toStage;
    private String fromStatus;
    private String toStatus;
    private String operator;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}