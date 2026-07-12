package com.pms.cost.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("pms_mold_cost")
public class MoldCost {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long moldId;
    private String moldCode;
    private String moldName;
    private BigDecimal materialCost;
    private BigDecimal processingCost;
    private BigDecimal laborCost;
    private BigDecimal maintenanceCost;
    private BigDecimal trialCost;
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