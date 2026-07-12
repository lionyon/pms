package com.pms.report.controller;

import com.pms.report.service.DashboardService;
import com.pms.report.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/report/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/overview")
    public DashboardDataVO overview() {
        return dashboardService.getDashboardData();
    }

    @GetMapping("/milestone")
    public MilestoneOverviewVO milestone() {
        return dashboardService.milestoneOverview();
    }

    @GetMapping("/progress")
    public ProjectProgressVO progress() {
        return dashboardService.projectProgress();
    }

    @GetMapping("/mold-status")
    public MoldStatusVO moldStatus() {
        return dashboardService.moldStatus();
    }

    @GetMapping("/quality")
    public QualityStatisticsVO quality() {
        return dashboardService.qualityStatistics();
    }

    @GetMapping("/cost")
    public CostSummaryVO cost() {
        return dashboardService.costSummary();
    }

    @GetMapping("/my-tasks")
    public List<MyTaskVO> myTasks(@RequestParam Long userId) {
        return dashboardService.myTasks(userId);
    }

    @GetMapping("/trend")
    public List<Map<String, Object>> trend() {
        return dashboardService.projectTrend();
    }

    @GetMapping("/dept-tasks")
    public List<Map<String, Object>> deptTasks(@RequestParam Long deptId) {
        return dashboardService.departmentTasks(deptId);
    }
}
