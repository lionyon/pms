package com.pms.supplier.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class EvaluationDTO {

    @NotNull(message = "供应商ID不能为空")
    private Long supplierId;

    private BigDecimal qualityScore;
    private BigDecimal deliveryScore;
    private BigDecimal serviceScore;
    private BigDecimal priceScore;
    private String evaluator;
    private String evaluationContent;
    private String remark;
}