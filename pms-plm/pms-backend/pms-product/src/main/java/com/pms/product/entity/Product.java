package com.pms.product.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_product")
public class Product extends BaseEntity {
    private String productCode;
    private String productName;
    private String productType;
    private String category;
    private String brand;
    private String model;
    private String specification;
    private String unit;
    private BigDecimal price;
    private String status;
    private String description;
    private String remark;
    private LocalDate launchDate;
}