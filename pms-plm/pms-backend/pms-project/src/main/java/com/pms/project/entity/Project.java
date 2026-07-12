package com.pms.project.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_project")
public class Project extends BaseEntity {
    private String projectCode;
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
    private Double progress;
    private String remark;
    private Long templateId;
}