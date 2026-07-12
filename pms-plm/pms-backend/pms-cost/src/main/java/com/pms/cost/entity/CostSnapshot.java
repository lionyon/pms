package com.pms.cost.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("pms_cost_snapshot")
public class CostSnapshot {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String productCode;
    private String productName;
    private BigDecimal totalCost;
    private LocalDate snapshotDate;
    private String snapshotType;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}