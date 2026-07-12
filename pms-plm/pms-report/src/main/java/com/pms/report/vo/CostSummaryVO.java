package com.pms.report.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CostSummaryVO {
    private BigDecimal totalBudget;
    private BigDecimal totalActual;
    private BigDecimal totalDeviation;
    private Double deviationRate;
}
