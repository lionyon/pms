package com.pms.part.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class PartUpdateDTO {
    @NotNull(message = "ID不能为空")
    private Long id;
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