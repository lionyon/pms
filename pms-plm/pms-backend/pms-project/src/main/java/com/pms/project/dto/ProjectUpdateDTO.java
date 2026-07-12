package com.pms.project.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
public class ProjectUpdateDTO {
    @NotNull(message = "ID不能为空")
    private Long id;
    private String projectName;
    private String projectType;
    private String status;
    private Integer priority;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate actualStartDate;
    private LocalDate actualEndDate;
    private String customerName;
    private String department;
    private Long managerId;
    private String managerName;
    private String remark;
}