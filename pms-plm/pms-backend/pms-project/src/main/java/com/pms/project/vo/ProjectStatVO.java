package com.pms.project.vo;

import lombok.Data;

@Data
public class ProjectStatVO {
    private Long projectId;
    private String projectName;
    private Integer totalTasks;
    private Integer completedTasks;
    private Integer inProgressTasks;
    private Integer pendingTasks;
    private Integer delayedTasks;
    private Double progress;
    private Integer totalMilestones;
    private Integer completedMilestones;
    private Integer memberCount;
}