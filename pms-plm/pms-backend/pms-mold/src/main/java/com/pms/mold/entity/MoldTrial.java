package com.pms.mold.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("pms_mold_trial")
public class MoldTrial {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long moldId;
    private String trialCode;
    private LocalDate trialDate;
    private String trialResult;
    private String inspector;
    private Integer shotCount;
    private String productQuality;
    private String defectDescription;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}