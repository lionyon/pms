package com.pms.mold.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class MoldLifecycleDTO {

    @NotNull(message = "模具ID不能为空")
    private Long moldId;

    @NotNull(message = "目标阶段不能为空")
    private Integer toStage;

    @NotBlank(message = "目标状态不能为空")
    private String toStatus;

    @NotBlank(message = "操作人不能为空")
    private String operator;

    private String remark;
}