package com.pms.cost.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class BudgetVO {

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
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}