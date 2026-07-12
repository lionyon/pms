package com.pms.cost.vo;

import com.pms.cost.entity.CostSnapshot;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CostVO {

    private Long id;
    private String costType;
    private String referenceCode;
    private String referenceName;
    private BigDecimal materialCost;
    private BigDecimal laborCost;
    private BigDecimal processingCost;
    private BigDecimal manufacturingCost;
    private BigDecimal totalCost;
    private String costPeriod;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}