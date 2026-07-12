package com.pms.cost.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("pms_budget")
public class Budget {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String budgetCode;
    private String budgetName;
    private String budgetType;
    private String projectCode;
    private String projectName;
    private BigDecimal budgetAmount;
    private BigDecimal actualAmount;
    private BigDecimal remainingAmount;
    private BigDecimal usageRate;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}