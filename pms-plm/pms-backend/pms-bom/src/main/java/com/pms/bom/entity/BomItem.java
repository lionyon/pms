package com.pms.bom.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_bom_item")
public class BomItem extends BaseEntity {
    private Long bomId;
    private Long parentId;
    private String itemCode;
    private String itemName;
    private String itemType;
    private Long partId;
    private String partCode;
    private String partName;
    private BigDecimal quantity;
    private String unit;
    private Integer sortOrder;
    private Integer level;
    private String path;
    private String remark;
}