package com.pms.report.vo;

import lombok.Data;

@Data
public class MilestoneOverviewVO {
    private Integer totalProjects;
    private Integer completedThisWeek;
    private Integer accumulatedCompleted;
    private Integer inProgress;
    private Integer nextWeekExpected;
    private Integer overdue;
}
