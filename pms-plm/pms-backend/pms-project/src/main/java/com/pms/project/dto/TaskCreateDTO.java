package com.pms.project.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
public class TaskCreateDTO {
    @NotNull(message = "项目ID不能为空")
    private Long projectId;
    private Long parentId;
    @NotBlank(message = "任务名称不能为空")
    private String taskName;
    private String taskType;
    private String status;
    private Integer priority;
    private Integer sortOrder;
    private Long assigneeId;
    private String assigneeName;
    private String department;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer estimatedHours;
    private String description;
    private String remark;
}