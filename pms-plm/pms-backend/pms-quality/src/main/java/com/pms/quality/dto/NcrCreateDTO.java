package com.pms.quality.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
public class NcrCreateDTO {

    @NotBlank(message = "NCR类型不能为空")
    private String ncrType;

    @NotBlank(message = "来源不能为空")
    private String source;

    private String sourceId;

    @NotBlank(message = "产品编码不能为空")
    private String productCode;

    @NotBlank(message = "产品名称不能为空")
    private String productName;

    @NotBlank(message = "缺陷描述不能为空")
    private String defectDescription;

    @NotBlank(message = "严重程度不能为空")
    private String severity;

    private String responsiblePerson;
    private LocalDate dueDate;
    private String remark;
}