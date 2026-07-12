package com.pms.sample.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_sample")
public class Sample extends BaseEntity {
    private String sampleCode;
    private String sampleName;
    private String sampleType;
    private String material;
    private String color;
    private String texture;
    private String specification;
    private BigDecimal labL;
    private BigDecimal labA;
    private BigDecimal labB;
    private String status;
    private Long productId;
    private String productName;
    private String supplier;
    private String manufacturer;
    private LocalDate producedDate;
    private LocalDate receivedDate;
    private String storageLocation;
    private Integer quantity;
    private String unit;
    private String remark;
    private String filePath;
}