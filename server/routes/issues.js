const express = require('express');
const { v4: uuidv4 } = require('uuid');
const db = require('../db');

const router = express.Router();

router.get('/project/:projectId', (req, res) => {
  const { status, severity } = req.query;
  let sql = 'SELECT * FROM issues WHERE project_id = ?';
  const params = [req.params.projectId];

  if (status) { sql += ' AND status = ?'; params.push(status); }
  if (severity) { sql += ' AND severity = ?'; params.push(severity); }
  sql += ' ORDER BY created_at DESC';

  const issues = db.prepare(sql).all(...params);
  res.json(issues);
});

router.get('/:id', (req, res) => {
  const issue = db.prepare('SELECT * FROM issues WHERE id = ?').get(req.params.id);
  if (!issue) return res.status(404).json({ error: '问题不存在' });
  res.json(issue);
});

router.post('/', (req, res) => {
  const { project_id, task_id, title, description, severity, status, reported_by, assigned_to } = req.body;
  const id = uuidv4();
  const now = new Date().toISOString();

  db.prepare('INSERT INTO issues (id, project_id, task_id, title, description, severity, status, reported_by, assigned_to, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)')
    .run(id, project_id, task_id || null, title, description || '', severity || 'normal', status || 'open', reported_by || '', assigned_to || '', now);

  const issue = db.prepare('SELECT * FROM issues WHERE id = ?').get(id);
  res.status(201).json(issue);
});

router.put('/:id', (req, res) => {
  const existing = db.prepare('SELECT * FROM issues WHERE id = ?').get(req.params.id);
  if (!existing) return res.status(404).json({ error: '问题不存在' });

  const { title, description, severity, status, assigned_to } = req.body;
  const now = new Date().toISOString();
  const resolvedAt = status === 'resolved' && existing.status !== 'resolved' ? now : existing.resolved_at;

  db.prepare('UPDATE issues SET title = ?, description = ?, severity = ?, status = ?, assigned_to = ?, resolved_at = ? WHERE id = ?')
    .run(
      title || existing.title, description !== undefined ? description : existing.description,
      severity || existing.severity, status || existing.status,
      assigned_to !== undefined ? assigned_to : existing.assigned_to,
      resolvedAt, req.params.id
    );

  const issue = db.prepare('SELECT * FROM issues WHERE id = ?').get(req.params.id);
  res.json(issue);
});

router.delete('/:id', (req, res) => {
  const existing = db.prepare('SELECT * FROM issues WHERE id = ?').get(req.params.id);
  if (!existing) return res.status(404).json({ error: '问题不存在' });
  db.prepare('DELETE FROM issues WHERE id = ?').run(req.params.id);
  res.json({ success: true });
});

module.exports = router;