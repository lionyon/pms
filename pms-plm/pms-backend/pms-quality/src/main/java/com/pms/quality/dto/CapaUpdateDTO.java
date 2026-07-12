package com.pms.quality.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class CapaUpdateDTO {

    @NotNull(message = "CAPA ID不能为空")
    private Long id;

    private String correctiveAction;
    private String preventiveAction;
    private String status;
    private String verificationResult;
    private String verifier;
    private String remark;
}