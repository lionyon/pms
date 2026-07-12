package com.pms.cost.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("pms_product_cost")
public class ProductCost {

    @TableId(type = IdType.ASSIGN_ID)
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

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}