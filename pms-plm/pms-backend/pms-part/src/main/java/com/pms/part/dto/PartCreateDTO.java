package com.pms.part.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.math.BigDecimal;

@Data
public class PartCreateDTO {
    @NotBlank(message = "零件名称不能为空")
    @Size(max = 100)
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