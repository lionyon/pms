package com.pms.project.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class TaskQueryDTO {
    private Long projectId;
    private Long parentId;
    private String taskName;
    private String taskType;
    private String status;
    private Integer priority;
    private Long assigneeId;
    private String department;
    private LocalDate startDateBegin;
    private LocalDate startDateEnd;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}