package com.pms.bom.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class BomItemDTO {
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
    private String remark;
}