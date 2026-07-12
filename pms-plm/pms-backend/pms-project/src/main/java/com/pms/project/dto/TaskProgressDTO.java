package com.pms.project.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;

@Data
public class TaskProgressDTO {
    @NotNull(message = "任务ID不能为空")
    private Long taskId;
    @NotNull(message = "进度不能为空")
    private Double progress;
    private String remark;
}