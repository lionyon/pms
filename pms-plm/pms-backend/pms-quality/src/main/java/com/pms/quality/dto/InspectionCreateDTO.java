package com.pms.quality.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class InspectionCreateDTO {

    @NotBlank(message = "检验类型不能为空")
    private String inspectionType;

    private String batchNo;
    private String supplierName;

    @NotBlank(message = "零件编码不能为空")
    private String partCode;

    @NotBlank(message = "零件名称不能为空")
    private String partName;

    private Integer batchQuantity;
    private Integer sampleQuantity;
    private String inspector;
    private String remark;
    private List<InspectionDetailDTO> details;
}