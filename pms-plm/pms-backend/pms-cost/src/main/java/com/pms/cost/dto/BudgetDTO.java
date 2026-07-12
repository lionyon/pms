package com.pms.cost.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class BudgetDTO {

    private Long id;

    @NotBlank(message = "预算名称不能为空")
    private String budgetName;

    @NotBlank(message = "预算类型不能为空")
    private String budgetType;

    private String projectCode;
    private String projectName;

    @NotNull(message = "预算金额不能为空")
    private BigDecimal budgetAmount;

    private LocalDate startDate;
    private LocalDate endDate;
    private String remark;
}