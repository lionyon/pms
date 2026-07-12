package com.pms.report.vo;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class DashboardDataVO {
    private MilestoneOverviewVO milestoneOverview;
    private ProjectProgressVO projectProgress;
    private MoldStatusVO moldStatus;
    private QualityStatisticsVO qualityStatistics;
    private CostSummaryVO costSummary;
    private List<MyTaskVO> myTasks;
    private List<Map<String, Object>> projectTrend;
    private List<Map<String, Object>> departmentTasks;
}
