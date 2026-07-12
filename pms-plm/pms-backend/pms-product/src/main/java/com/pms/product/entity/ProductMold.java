package com.pms.product.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_product_mold")
public class ProductMold extends BaseEntity {
    private Long productId;
    private Long moldId;
    private String moldCode;
    private String moldName;
    private String moldType;
    private String supplier;
    private LocalDate manufactureDate;
    private Integer cavityCount;
    private String status;
    private String remark;
}