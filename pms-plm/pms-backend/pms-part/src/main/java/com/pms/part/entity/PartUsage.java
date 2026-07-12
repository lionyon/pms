package com.pms.part.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_part_usage")
public class PartUsage extends BaseEntity {
    private Long partId;
    private Long productId;
    private String productCode;
    private String productName;
    private Long bomId;
    private String bomCode;
    private BigDecimal quantity;
    private String unit;
    private String remark;
}