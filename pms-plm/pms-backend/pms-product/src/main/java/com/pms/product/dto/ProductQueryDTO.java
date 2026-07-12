package com.pms.product.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ProductQueryDTO {
    private String productCode;
    private String productName;
    private String productType;
    private String category;
    private String brand;
    private String status;
    private LocalDate launchDateStart;
    private LocalDate launchDateEnd;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}