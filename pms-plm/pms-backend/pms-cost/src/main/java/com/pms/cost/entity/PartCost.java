package com.pms.cost.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("pms_part_cost")
public class PartCost {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String partCode;
    private String partName;
    private BigDecimal materialCost;
    private BigDecimal processingCost;
    private BigDecimal surfaceTreatmentCost;
    private BigDecimal packagingCost;
    private BigDecimal transportationCost;
    private BigDecimal totalCost;
    private String costPeriod;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}