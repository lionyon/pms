const express = require('express');
const db = require('../db');

const router = express.Router();

router.get('/', (req, res) => {
  const totalProjects = db.prepare('SELECT COUNT(*) as count FROM projects').get();
  const activeProjects = db.prepare("SELECT COUNT(*) as count FROM projects WHERE status NOT IN ('completed', 'cancelled')").get();
  const completedProjects = db.prepare("SELECT COUNT(*) as count FROM projects WHERE status = 'completed'").get();

  const totalTasks = db.prepare('SELECT COUNT(*) as count FROM tasks').get();
  const completedTasks = db.prepare("SELECT COUNT(*) as count FROM tasks WHERE status = 'done'").get();
  const inProgressTasks = db.prepare("SELECT COUNT(*) as count FROM tasks WHERE status = 'in_progress'").get();

  const openIssues = db.prepare("SELECT COUNT(*) as count FROM issues WHERE status = 'open'").get();
  const criticalIssues = db.prepare("SELECT COUNT(*) as count FROM issues WHERE status = 'open' AND severity = 'critical'").get();

  const activeSuppliers = db.prepare("SELECT COUNT(*) as count FROM suppliers WHERE status = 'active'").get();

  const taskByStatus = db.prepare("SELECT status, COUNT(*) as count FROM tasks GROUP BY status").all();
  const projectByStatus = db.prepare("SELECT status, COUNT(*) as count FROM projects GROUP BY status").all();

  const recentProjects = db.prepare("SELECT id, name, code, status, progress, target_date FROM projects ORDER BY updated_at DESC LIMIT 5").all();

  const overdueMilestones = db.prepare(`
    SELECT m.*, p.name as project_name FROM milestones m
    JOIN projects p ON m.project_id = p.id
    WHERE m.status != 'completed' AND m.target_date < date('now')
    ORDER BY m.target_date LIMIT 10
  `).all();

  res.json({
    totalProjects: totalProjects.count,
    activeProjects: activeProjects.count,
    completedProjects: completedProjects.count,
    totalTasks: totalTasks.count,
    completedTasks: completedTasks.count,
    inProgressTasks: inProgressTasks.count,
    openIssues: openIssues.count,
    criticalIssues: criticalIssues.count,
    activeSuppliers: activeSuppliers.count,
    taskByStatus,
    projectByStatus,
    recentProjects,
    overdueMilestones,
  });
});

module.exports = router;