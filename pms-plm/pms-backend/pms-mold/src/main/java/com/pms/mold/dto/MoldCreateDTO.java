package com.pms.mold.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class MoldCreateDTO {

    @NotBlank(message = "模具编码不能为空")
    private String moldCode;

    @NotBlank(message = "模具名称不能为空")
    private String moldName;

    @NotBlank(message = "模具类型不能为空")
    private String moldType;

    private String specification;
    private String material;

    @NotNull(message = "腔数不能为空")
    private Integer cavityCount;

    private BigDecimal moldCost;
    private String manufacturer;
    private LocalDate manufactureDate;
    private LocalDate acceptanceDate;
    private Integer designedShotCount;
    private Integer maintenanceCycle;
    private String location;
    private String remark;
}