package com.pms.part.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class PartQueryDTO {
    private String partCode;
    private String partName;
    private String partType;
    private String categoryId;
    private String material;
    private String status;
    private String supplierCode;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}