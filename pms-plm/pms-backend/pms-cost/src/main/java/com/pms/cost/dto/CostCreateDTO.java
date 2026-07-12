package com.pms.cost.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class CostCreateDTO {

    @NotBlank(message = "成本类型不能为空")
    private String costType;

    private String productCode;
    private String productName;
    private String partCode;
    private String partName;
    private String moldCode;
    private String moldName;

    @NotNull(message = "物料成本不能为空")
    private BigDecimal materialCost;

    private BigDecimal laborCost;
    private BigDecimal manufacturingCost;
    private BigDecimal processingCost;
    private BigDecimal totalCost;
    private String costPeriod;
    private String remark;
}