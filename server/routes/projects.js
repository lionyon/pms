const express = require('express');
const { v4: uuidv4 } = require('uuid');
const db = require('../db');

const router = express.Router();

router.get('/', (req, res) => {
  const { status, search } = req.query;
  let sql = 'SELECT * FROM projects';
  const conditions = [];
  const params = [];

  if (status) {
    conditions.push('status = ?');
    params.push(status);
  }
  if (search) {
    conditions.push('(name LIKE ? OR code LIKE ? OR vehicle_model LIKE ? OR part_category LIKE ?)');
    const s = `%${search}%`;
    params.push(s, s, s, s);
  }
  if (conditions.length > 0) {
    sql += ' WHERE ' + conditions.join(' AND ');
  }
  sql += ' ORDER BY created_at DESC';

  const rows = db.prepare(sql).all(...params);
  res.json(rows);
});

router.get('/:id', (req, res) => {
  const project = db.prepare('SELECT * FROM projects WHERE id = ?').get(req.params.id);
  if (!project) return res.status(404).json({ error: '项目不存在' });

  const phases = db.prepare('SELECT * FROM phases WHERE project_id = ? ORDER BY phase_order').all(req.params.id);
  const tasks = db.prepare('SELECT * FROM tasks WHERE project_id = ? ORDER BY created_at DESC').all(req.params.id);
  const milestones = db.prepare('SELECT * FROM milestones WHERE project_id = ? ORDER BY target_date').all(req.params.id);
  const supplierIds = db.prepare('SELECT supplier_id, role FROM project_suppliers WHERE project_id = ?').all(req.params.id);
  const suppliers = supplierIds.map(s => {
    const supplier = db.prepare('SELECT * FROM suppliers WHERE id = ?').get(s.supplier_id);
    return { ...supplier, role: s.role };
  });
  const documents = db.prepare('SELECT * FROM documents WHERE project_id = ? ORDER BY created_at DESC').all(req.params.id);
  const qualityChecks = db.prepare('SELECT * FROM quality_checks WHERE project_id = ? ORDER BY created_at DESC').all(req.params.id);
  const issues = db.prepare('SELECT * FROM issues WHERE project_id = ? ORDER BY created_at DESC').all(req.params.id);

  res.json({ ...project, phases, tasks, milestones, suppliers, documents, qualityChecks, issues });
});

router.post('/', (req, res) => {
  const { name, code, description, vehicle_model, part_category, status, priority, start_date, target_date, budget, manager } = req.body;
  const id = uuidv4();
  const now = new Date().toISOString();

  db.prepare(`
    INSERT INTO projects (id, name, code, description, vehicle_model, part_category, status, priority, start_date, target_date, budget, manager, progress, created_at, updated_at)
    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, ?, ?)
  `).run(id, name, code, description || '', vehicle_model || '', part_category || '', status || 'planning', priority || 'normal', start_date, target_date, budget || 0, manager || '', now, now);

  const project = db.prepare('SELECT * FROM projects WHERE id = ?').get(id);
  res.status(201).json(project);
});

router.put('/:id', (req, res) => {
  const existing = db.prepare('SELECT * FROM projects WHERE id = ?').get(req.params.id);
  if (!existing) return res.status(404).json({ error: '项目不存在' });

  const { name, code, description, vehicle_model, part_category, status, priority, start_date, target_date, actual_end_date, budget, manager, progress } = req.body;
  const now = new Date().toISOString();

  db.prepare(`
    UPDATE projects SET
      name = ?, code = ?, description = ?, vehicle_model = ?, part_category = ?,
      status = ?, priority = ?, start_date = ?, target_date = ?, actual_end_date = ?,
      budget = ?, manager = ?, progress = ?, updated_at = ?
    WHERE id = ?
  `).run(
    name || existing.name,
    code || existing.code,
    description !== undefined ? description : existing.description,
    vehicle_model !== undefined ? vehicle_model : existing.vehicle_model,
    part_category !== undefined ? part_category : existing.part_category,
    status || existing.status,
    priority || existing.priority,
    start_date || existing.start_date,
    target_date || existing.target_date,
    actual_end_date !== undefined ? actual_end_date : existing.actual_end_date,
    budget !== undefined ? budget : existing.budget,
    manager !== undefined ? manager : existing.manager,
    progress !== undefined ? progress : existing.progress,
    now,
    req.params.id
  );

  const project = db.prepare('SELECT * FROM projects WHERE id = ?').get(req.params.id);
  res.json(project);
});

router.delete('/:id', (req, res) => {
  const existing = db.prepare('SELECT * FROM projects WHERE id = ?').get(req.params.id);
  if (!existing) return res.status(404).json({ error: '项目不存在' });
  db.prepare('DELETE FROM projects WHERE id = ?').run(req.params.id);
  res.json({ success: true });
});

router.get('/:id/stats', (req, res) => {
  const projectId = req.params.id;
  const totalTasks = db.prepare('SELECT COUNT(*) as count FROM tasks WHERE project_id = ?').get(projectId);
  const completedTasks = db.prepare("SELECT COUNT(*) as count FROM tasks WHERE project_id = ? AND status = 'done'").get(projectId);
  const totalIssues = db.prepare('SELECT COUNT(*) as count FROM issues WHERE project_id = ?').get(projectId);
  const openIssues = db.prepare("SELECT COUNT(*) as count FROM issues WHERE project_id = ? AND status = 'open'").get(projectId);
  const totalMilestones = db.prepare('SELECT COUNT(*) as count FROM milestones WHERE project_id = ?').get(projectId);
  const completedMilestones = db.prepare("SELECT COUNT(*) as count FROM milestones WHERE project_id = ? AND status = 'completed'").get(projectId);

  res.json({
    totalTasks: totalTasks.count,
    completedTasks: completedTasks.count,
    totalIssues: totalIssues.count,
    openIssues: openIssues.count,
    totalMilestones: totalMilestones.count,
    completedMilestones: completedMilestones.count,
  });
});

module.exports = router;