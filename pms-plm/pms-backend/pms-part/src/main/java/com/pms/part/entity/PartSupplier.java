package com.pms.part.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_part_supplier")
public class PartSupplier extends BaseEntity {
    private Long partId;
    private String supplierCode;
    private String supplierName;
    private String contactPerson;
    private String contactPhone;
    private BigDecimal price;
    private String currency;
    private Integer leadTime;
    private Integer moq;
    private Boolean isPrimary;
    private String remark;
}