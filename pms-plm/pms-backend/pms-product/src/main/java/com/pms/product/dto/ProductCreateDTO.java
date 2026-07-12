package com.pms.product.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class ProductCreateDTO {
    @NotBlank(message = "产品名称不能为空")
    @Size(max = 100)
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
    private List<Long> sampleIds;
    private List<Long> moldIds;
}