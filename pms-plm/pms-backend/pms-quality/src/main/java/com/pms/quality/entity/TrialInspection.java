package com.pms.quality.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("pms_trial_inspection")
public class TrialInspection {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String inspectionCode;
    private Long moldId;
    private String moldCode;
    private String partCode;
    private String partName;
    private Integer trialShotCount;
    private Integer sampleQuantity;
    private Integer qualifiedQuantity;
    private Integer defectiveQuantity;
    private String inspectionResult;
    private String inspector;
    private LocalDate inspectionDate;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}