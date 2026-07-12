package com.pms.sample.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class SampleUpdateDTO {
    @NotNull(message = "ID不能为空")
    private Long id;
    private String sampleName;
    private String sampleType;
    private String material;
    private String color;
    private String texture;
    private String specification;
    private BigDecimal labL;
    private BigDecimal labA;
    private BigDecimal labB;
    private String status;
    private Long productId;
    private String productName;
    private String supplier;
    private String manufacturer;
    private LocalDate producedDate;
    private LocalDate receivedDate;
    private String storageLocation;
    private Integer quantity;
    private String unit;
    private String remark;
}