package com.pms.project.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class ProjectQueryDTO {
    private String projectCode;
    private String projectName;
    private String projectType;
    private String status;
    private String customerName;
    private String department;
    private Long managerId;
    private LocalDate startDateBegin;
    private LocalDate startDateEnd;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}