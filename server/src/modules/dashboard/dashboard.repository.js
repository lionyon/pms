const db = require('../../database');

function getStats() {
  const stats = {};

  const projectCounts = db.prepare(`
    SELECT
      COUNT(*) as totalProjects,
      SUM(CASE WHEN status IN ('planning', 'in_progress') THEN 1 ELSE 0 END) as activeProjects,
      SUM(CASE WHEN status = 'completed' THEN 1 ELSE 0 END) as completedProjects
    FROM projects
  `).get();
  Object.assign(stats, projectCounts);

  const taskCounts = db.prepare(`
    SELECT
      COUNT(*) as totalTasks,
      SUM(CASE WHEN status = 'done' THEN 1 ELSE 0 END) as completedTasks,
      SUM(CASE WHEN status = 'in_progress' THEN 1 ELSE 0 END) as inProgressTasks
    FROM tasks
  `).get();
  Object.assign(stats, taskCounts);

  const issueCounts = db.prepare(`
    SELECT
      COUNT(*) as openIssues,
      SUM(CASE WHEN severity = 'critical' THEN 1 ELSE 0 END) as criticalIssues
    FROM issues WHERE status IN ('open', 'in_progress')
  `).get();
  Object.assign(stats, issueCounts);

  const supplierCount = db.prepare(
    "SELECT COUNT(*) as activeSuppliers FROM suppliers WHERE status = 'active'"
  ).get();
  Object.assign(stats, supplierCount);

  const taskByStatus = db.prepare(`
    SELECT status, COUNT(*) as count FROM tasks GROUP BY status
  `).all();
  stats.taskByStatus = taskByStatus;

  const projectByStatus = db.prepare(`
    SELECT status, COUNT(*) as count FROM projects GROUP BY status
  `).all();
  stats.projectByStatus = projectByStatus;

  const recentProjects = db.prepare(`
    SELECT id, name, code, status, priority, start_date, target_date, progress
    FROM projects ORDER BY updated_at DESC LIMIT 5
  `).all();
  stats.recentProjects = recentProjects;

  const overdueMilestones = db.prepare(`
    SELECT m.*, p.name as project_name
    FROM milestones m
    JOIN projects p ON m.project_id = p.id
    WHERE m.target_date < datetime('now') AND m.status NOT IN ('completed')
    ORDER BY m.target_date ASC
  `).all();
  stats.overdueMilestones = overdueMilestones;

  return stats;
}

module.exports = { getStats };