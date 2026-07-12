package com.pms.quality.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("pms_inspection_plan")
public class InspectionPlan {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String planCode;
    private String planType;
    private String partCode;
    private String partName;
    private String inspectionItem;
    private String standardValue;
    private String upperLimit;
    private String lowerLimit;
    private String inspectionMethod;
    private String inspectionTool;
    private Integer frequency;
    private Boolean isActive;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}