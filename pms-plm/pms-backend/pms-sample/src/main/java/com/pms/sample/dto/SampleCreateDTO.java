package com.pms.sample.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class SampleCreateDTO {
    @NotBlank(message = "样件名称不能为空")
    @Size(max = 100, message = "样件名称长度不能超过100")
    private String sampleName;

    @NotBlank(message = "样件类型不能为空")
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