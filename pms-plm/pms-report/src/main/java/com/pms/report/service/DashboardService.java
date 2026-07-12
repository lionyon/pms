package com.pms.report.service;

import com.pms.report.vo.*;

import java.util.List;
import java.util.Map;

public interface DashboardService {
    DashboardDataVO getDashboardData();
    MilestoneOverviewVO milestoneOverview();
    ProjectProgressVO projectProgress();
    MoldStatusVO moldStatus();
    QualityStatisticsVO qualityStatistics();
    CostSummaryVO costSummary();
    List<MyTaskVO> myTasks(Long userId);
    List<Map<String, Object>> projectTrend();
    List<Map<String, Object>> departmentTasks(Long deptId);
}
