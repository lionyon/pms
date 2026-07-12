package com.pms.product.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_product_sample")
public class ProductSample extends BaseEntity {
    private Long productId;
    private Long sampleId;
    private String sampleCode;
    private String sampleName;
    private Integer quantity;
    private String remark;
}