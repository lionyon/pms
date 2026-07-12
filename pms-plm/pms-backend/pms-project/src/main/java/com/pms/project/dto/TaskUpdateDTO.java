package com.pms.project.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
public class TaskUpdateDTO {
    @NotNull(message = "ID不能为空")
    private Long id;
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
    private LocalDate actualStartDate;
    private LocalDate actualEndDate;
    private Integer estimatedHours;
    private Integer actualHours;
    private String description;
    private String remark;
}