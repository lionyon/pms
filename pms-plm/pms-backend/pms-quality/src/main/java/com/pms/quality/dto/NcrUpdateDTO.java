package com.pms.quality.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class NcrUpdateDTO {

    @NotNull(message = "NCR ID不能为空")
    private Long id;

    private String rootCause;
    private String disposition;
    private String handler;
    private String status;
    private String remark;
}