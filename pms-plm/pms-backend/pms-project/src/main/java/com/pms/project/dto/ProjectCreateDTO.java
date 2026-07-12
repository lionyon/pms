package com.pms.project.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

@Data
public class ProjectCreateDTO {
    @NotBlank(message = "项目名称不能为空")
    @Size(max = 100)
    private String projectName;
    private String projectType;
    private String status;
    private Integer priority;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private String customerName;
    private String department;
    private Long managerId;
    private String managerName;
    private String remark;
    private Long templateId;
    private List<Long> productIds;
    private List<ProjectMemberDTO> members;
}