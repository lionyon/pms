package com.pms.change.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class ApprovalDTO {

    @NotNull(message = "变更ID不能为空")
    private Long changeId;

    @NotBlank(message = "任务ID不能为空")
    private String taskId;

    @NotBlank(message = "审批结果不能为空")
    private String approveResult;

    private String approveComment;
}