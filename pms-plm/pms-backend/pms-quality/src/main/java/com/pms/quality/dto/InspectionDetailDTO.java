package com.pms.quality.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class InspectionDetailDTO {

    @NotBlank(message = "检验项目不能为空")
    private String inspectionItem;

    private String standardValue;
    private String actualValue;
    private String result;
    private String remark;
}