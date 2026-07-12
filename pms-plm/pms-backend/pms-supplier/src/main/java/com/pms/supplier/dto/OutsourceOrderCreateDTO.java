package com.pms.supplier.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class OutsourceOrderCreateDTO {

    @NotNull(message = "供应商ID不能为空")
    private Long supplierId;

    @NotBlank(message = "零件编码不能为空")
    private String partCode;

    @NotBlank(message = "零件名称不能为空")
    private String partName;

    @NotNull(message = "数量不能为空")
    private Integer quantity;

    private BigDecimal unitPrice;
    private BigDecimal totalAmount;
    private LocalDate expectedDeliveryDate;
    private String remark;
}