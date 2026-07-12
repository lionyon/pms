package com.pms.cost.vo;

import com.pms.cost.entity.CostSnapshot;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ProductCostVO {

    private Long id;
    private String productCode;
    private String productName;
    private BigDecimal materialCost;
    private BigDecimal laborCost;
    private BigDecimal manufacturingCost;
    private BigDecimal moldAmortizationCost;
    private BigDecimal managementCost;
    private BigDecimal totalCost;
    private BigDecimal profitMargin;
    private BigDecimal suggestedPrice;
    private String costPeriod;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    private List<CostSnapshot> snapshots;
}