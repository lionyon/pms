package com.pms.part.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_part")
public class Part extends BaseEntity {
    private String partCode;
    private String partName;
    private String partType;
    private String specification;
    private String material;
    private BigDecimal weight;
    private String unit;
    private String categoryId;
    private String categoryName;
    private String status;
    private String supplierCode;
    private String supplierName;
    private BigDecimal price;
    private String drawingNo;
    private String remark;
}