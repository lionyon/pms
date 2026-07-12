package com.pms.quality.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("pms_trial_inspection_detail")
public class TrialInspectionDetail {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long inspectionId;
    private String inspectionItem;
    private String dimension;
    private String standardValue;
    private String upperLimit;
    private String lowerLimit;
    private String actualValue;
    private String result;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}