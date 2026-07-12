package com.pms.product.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ProductUpdateDTO {
    @NotNull(message = "ID不能为空")
    private Long id;
    private String productName;
    private String productType;
    private String category;
    private String brand;
    private String model;
    private String specification;
    private String unit;
    private BigDecimal price;
    private String status;
    private String description;
    private String remark;
    private LocalDate launchDate;
}