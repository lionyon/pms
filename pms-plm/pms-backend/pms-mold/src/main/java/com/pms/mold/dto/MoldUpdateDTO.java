package com.pms.mold.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class MoldUpdateDTO {

    @NotNull(message = "模具ID不能为空")
    private Long id;

    private String moldName;
    private String moldType;
    private String specification;
    private String material;
    private Integer cavityCount;
    private Integer maintenanceCycle;
    private String location;
    private String remark;
}