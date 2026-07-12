package com.pms.product.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_product_cost")
public class ProductCost extends BaseEntity {
    private Long productId;
    private String costType;
    private String costName;
    private BigDecimal amount;
    private String currency;
    private String period;
    private String remark;
}