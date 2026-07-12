package com.pms.report.service.impl;

import com.pms.report.service.DashboardService;
import com.pms.report.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public DashboardDataVO getDashboardData() {
        DashboardDataVO vo = new DashboardDataVO();
        vo.setMilestoneOverview(milestoneOverview());
        vo.setProjectProgress(projectProgress());
        vo.setMoldStatus(moldStatus());
        vo.setQualityStatistics(qualityStatistics());
        vo.setCostSummary(costSummary());
        return vo;
    }

    @Override
    public MilestoneOverviewVO milestoneOverview() {
        MilestoneOverviewVO vo = new MilestoneOverviewVO();
        String sql = "SELECT " +
                "COUNT(*) AS total_projects, " +
                "SUM(CASE WHEN status = 'completed' AND YEARWEEK(update_time, 1) = YEARWEEK(CURDATE(), 1) THEN 1 ELSE 0 END) AS completed_this_week, " +
                "SUM(CASE WHEN status = 'completed' THEN 1 ELSE 0 END) AS accumulated_completed, " +
                "SUM(CASE WHEN status = 'in_progress' THEN 1 ELSE 0 END) AS in_progress, " +
                "SUM(CASE WHEN status = 'pending' AND DATEDIFF(plan_start_date, CURDATE()) BETWEEN 0 AND 7 THEN 1 ELSE 0 END) AS next_week_expected, " +
                "SUM(CASE WHEN status != 'completed' AND plan_end_date < CURDATE() THEN 1 ELSE 0 END) AS overdue " +
                "FROM project WHERE deleted = 0";
        List<Map<String, Object>> list = jdbcTemplate.queryForList(sql);
        if (!list.isEmpty()) {
            Map<String, Object> row = list.get(0);
            vo.setTotalProjects(toInt(row.get("total_projects")));
            vo.setCompletedThisWeek(toInt(row.get("completed_this_week")));
            vo.setAccumulatedCompleted(toInt(row.get("accumulated_completed")));
            vo.setInProgress(toInt(row.get("in_progress")));
            vo.setNextWeekExpected(toInt(row.get("next_week_expected")));
            vo.setOverdue(toInt(row.get("overdue")));
        }
        return vo;
    }

    @Override
    public ProjectProgressVO projectProgress() {
        ProjectProgressVO vo = new ProjectProgressVO();
        String sql = "SELECT " +
                "COUNT(*) AS total, " +
                "SUM(CASE WHEN status = 'not_started' THEN 1 ELSE 0 END) AS not_started, " +
                "SUM(CASE WHEN status = 'in_progress' THEN 1 ELSE 0 END) AS in_progress, " +
                "SUM(CASE WHEN status = 'completed' THEN 1 ELSE 0 END) AS completed, " +
                "SUM(CASE WHEN status = 'suspended' THEN 1 ELSE 0 END) AS suspended " +
                "FROM project WHERE deleted = 0";
        List<Map<String, Object>> list = jdbcTemplate.queryForList(sql);
        if (!list.isEmpty()) {
            Map<String, Object> row = list.get(0);
            int total = toInt(row.get("total"));
            int completed = toInt(row.get("completed"));
            vo.setTotal(total);
            vo.setNotStarted(toInt(row.get("not_started")));
            vo.setInProgress(toInt(row.get("in_progress")));
            vo.setCompleted(completed);
            vo.setSuspended(toInt(row.get("suspended")));
            vo.setCompletionRate(total > 0 ? (double) completed / total * 100 : 0.0);
        }
        return vo;
    }

    @Override
    public MoldStatusVO moldStatus() {
        MoldStatusVO vo = new MoldStatusVO();
        String sql = "SELECT " +
                "COUNT(*) AS total, " +
                "SUM(CASE WHEN status = 'design' THEN 1 ELSE 0 END) AS design, " +
                "SUM(CASE WHEN status = 'manufacturing' THEN 1 ELSE 0 END) AS manufacturing, " +
                "SUM(CASE WHEN status = 'trial' THEN 1 ELSE 0 END) AS trial, " +
                "SUM(CASE WHEN status = 'completed' THEN 1 ELSE 0 END) AS completed, " +
                "SUM(CASE WHEN status = 'abnormal' THEN 1 ELSE 0 END) AS abnormal " +
                "FROM mold WHERE deleted = 0";
        List<Map<String, Object>> list = jdbcTemplate.queryForList(sql);
        if (!list.isEmpty()) {
            Map<String, Object> row = list.get(0);
            vo.setTotal(toInt(row.get("total")));
            vo.setDesign(toInt(row.get("design")));
            vo.setManufacturing(toInt(row.get("manufacturing")));
            vo.setTrial(toInt(row.get("trial")));
            vo.setCompleted(toInt(row.get("completed")));
            vo.setAbnormal(toInt(row.get("abnormal")));
        }
        return vo;
    }

    @Override
    public QualityStatisticsVO qualityStatistics() {
        QualityStatisticsVO vo = new QualityStatisticsVO();
        String sql = "SELECT " +
                "COUNT(*) AS total_inspections, " +
                "SUM(CASE WHEN result = 'pass' THEN 1 ELSE 0 END) AS passed, " +
                "SUM(CASE WHEN result = 'fail' THEN 1 ELSE 0 END) AS failed, " +
                "SUM(CASE WHEN result = 'pending' THEN 1 ELSE 0 END) AS pending " +
                "FROM quality_inspection WHERE deleted = 0";
        List<Map<String, Object>> list = jdbcTemplate.queryForList(sql);
        if (!list.isEmpty()) {
            Map<String, Object> row = list.get(0);
            int total = toInt(row.get("total_inspections"));
            int passed = toInt(row.get("passed"));
            vo.setTotalInspections(total);
            vo.setPassed(passed);
            vo.setFailed(toInt(row.get("failed")));
            vo.setPending(toInt(row.get("pending")));
            vo.setPassRate(total > 0 ? (double) passed / total * 100 : 0.0);
        }
        return vo;
    }

    @Override
    public CostSummaryVO costSummary() {
        CostSummaryVO vo = new CostSummaryVO();
        String sql = "SELECT " +
                "COALESCE(SUM(budget), 0) AS total_budget, " +
                "COALESCE(SUM(actual_cost), 0) AS total_actual " +
                "FROM project_cost WHERE deleted = 0";
        List<Map<String, Object>> list = jdbcTemplate.queryForList(sql);
        if (!list.isEmpty()) {
            Map<String, Object> row = list.get(0);
            BigDecimal budget = toBigDecimal(row.get("total_budget"));
            BigDecimal actual = toBigDecimal(row.get("total_actual"));
            vo.setTotalBudget(budget);
            vo.setTotalActual(actual);
            vo.setTotalDeviation(actual.subtract(budget));
            if (budget.compareTo(BigDecimal.ZERO) != 0) {
                vo.setDeviationRate(actual.subtract(budget).doubleValue() / budget.doubleValue() * 100);
            } else {
                vo.setDeviationRate(0.0);
            }
        }
        return vo;
    }

    @Override
    public List<MyTaskVO> myTasks(Long userId) {
        String sql = "SELECT t.id, t.task_name, p.name AS project_name, t.status, t.priority, t.due_date, " +
                "u.real_name AS assignee_name FROM task t " +
                "LEFT JOIN project p ON t.project_id = p.id " +
                "LEFT JOIN sys_user u ON t.assignee_id = u.id " +
                "WHERE t.assignee_id = ? AND t.deleted = 0 " +
                "ORDER BY t.priority DESC, t.due_date ASC LIMIT 20";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            MyTaskVO vo = new MyTaskVO();
            vo.setId(rs.getLong("id"));
            vo.setTaskName(rs.getString("task_name"));
            vo.setProjectName(rs.getString("project_name"));
            vo.setStatus(rs.getString("status"));
            vo.setPriority(rs.getInt("priority"));
            vo.setDueDate(rs.getTimestamp("due_date") != null ? rs.getTimestamp("due_date").toLocalDateTime() : null);
            vo.setAssigneeName(rs.getString("assignee_name"));
            return vo;
        }, userId);
    }

    @Override
    public List<Map<String, Object>> projectTrend() {
        String sql = "SELECT DATE_FORMAT(create_time, '%Y-%m') AS month, COUNT(*) AS count " +
                "FROM project WHERE deleted = 0 " +
                "GROUP BY DATE_FORMAT(create_time, '%Y-%m') ORDER BY month ASC LIMIT 12";
        return jdbcTemplate.queryForList(sql);
    }

    @Override
    public List<Map<String, Object>> departmentTasks(Long deptId) {
        String sql = "SELECT d.name AS dept_name, COUNT(t.id) AS task_count " +
                "FROM task t LEFT JOIN sys_user u ON t.assignee_id = u.id " +
                "LEFT JOIN sys_dept d ON u.dept_id = d.id " +
                "WHERE t.deleted = 0 AND u.dept_id = ? " +
                "GROUP BY d.name";
        return jdbcTemplate.queryForList(sql, deptId);
    }

    private Integer toInt(Object obj) {
        if (obj == null) return 0;
        if (obj instanceof Number) return ((Number) obj).intValue();
        return 0;
    }

    private BigDecimal toBigDecimal(Object obj) {
        if (obj == null) return BigDecimal.ZERO;
        if (obj instanceof BigDecimal) return (BigDecimal) obj;
        return new BigDecimal(obj.toString());
    }
}
