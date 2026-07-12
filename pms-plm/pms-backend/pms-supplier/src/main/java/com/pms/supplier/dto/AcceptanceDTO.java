package com.pms.supplier.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
public class AcceptanceDTO {

    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    private Integer acceptanceQuantity;
    private Integer qualifiedQuantity;
    private Integer defectiveQuantity;
    private String acceptanceResult;
    private String inspector;
    private String remark;
}