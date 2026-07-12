package com.pms.product.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_product_document")
public class ProductDocument extends BaseEntity {
    private Long productId;
    private String documentName;
    private String documentType;
    private String filePath;
    private Long fileSize;
    private String version;
    private String status;
    private String remark;
}