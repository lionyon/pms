package com.pms.change.vo;

import lombok.Data;

import java.util.List;

@Data
public class ApprovalFlowVO {

    private Long id;
    private String changeType;
    private String flowName;
    private String processDefinitionKey;
    private List<String> approvalChain;
    private Boolean isActive;
}