package com.pms.project.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;

@Data
public class TaskAssignDTO {
    @NotNull(message = "任务ID不能为空")
    private Long taskId;
    @NotNull(message = "指派人ID不能为空")
    private Long assigneeId;
    private String assigneeName;
    private String department;
}