package com.pms.mold.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
public class MoldTrialDTO {

    @NotNull(message = "模具ID不能为空")
    private Long moldId;

    @NotBlank(message = "试模编号不能为空")
    private String trialCode;

    private LocalDate trialDate;
    private String trialResult;
    private String inspector;
    private Integer shotCount;
    private String productQuality;
    private String defectDescription;
    private String remark;
}