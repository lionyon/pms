package com.pms.change.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class FlowConfigDTO {

    private Long id;

    @NotBlank(message = "变更类型不能为空")
    private String changeType;

    private String flowName;
    private String processDefinitionKey;
    private String approvalChain;
    private Integer orderNo;
    private String approverRole;
    private String approverUser;
    private Boolean isActive;
}