package com.pms.bom.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_bom_header")
public class BomHeader extends BaseEntity {
    private String bomCode;
    private String bomName;
    private String bomType;
    private String version;
    private Long productId;
    private String productCode;
    private String productName;
    private String status;
    private Integer totalItems;
    private String remark;
    private Boolean isLatest;
}