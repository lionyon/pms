package com.pms.mold.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class MoldMaintenanceDTO {

    @NotNull(message = "模具ID不能为空")
    private Long moldId;

    @NotBlank(message = "维修类型不能为空")
    private String maintenanceType;

    @NotBlank(message = "维修内容不能为空")
    private String maintenanceContent;

    private LocalDate planDate;
    private LocalDate actualDate;
    private String maintainer;
    private BigDecimal cost;
    private String status;
    private String result;
    private String remark;
}