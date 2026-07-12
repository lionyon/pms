package com.pms.quality.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.time.LocalDate;

@Data
public class CapaCreateDTO {

    private Long ncrId;

    @NotBlank(message = "措施类型不能为空")
    private String actionType;

    @NotBlank(message = "描述不能为空")
    private String description;

    private String rootCause;
    private String correctiveAction;
    private String preventiveAction;
    private String responsiblePerson;
    private LocalDate planDate;
    private String remark;
}