package com.pms.project.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_task")
public class Task extends BaseEntity {
    private Long projectId;
    private Long parentId;
    private String taskCode;
    private String taskName;
    private String taskType;
    private String status;
    private Integer priority;
    private Double progress;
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
    private Integer level;
    private String path;
}