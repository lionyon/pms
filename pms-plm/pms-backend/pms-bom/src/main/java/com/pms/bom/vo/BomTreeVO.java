package com.pms.bom.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class BomTreeVO {
    private Long id;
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
    private List<BomTreeVO> children;
}