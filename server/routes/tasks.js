const express = require('express');
const { v4: uuidv4 } = require('uuid');
const db = require('../db');

const router = express.Router();

router.get('/project/:projectId', (req, res) => {
  const { status, priority, phase_id } = req.query;
  let sql = 'SELECT * FROM tasks WHERE project_id = ?';
  const params = [req.params.projectId];

  if (status) {
    sql += ' AND status = ?';
    params.push(status);
  }
  if (priority) {
    sql += ' AND priority = ?';
    params.push(priority);
  }
  if (phase_id) {
    sql += ' AND phase_id = ?';
    params.push(phase_id);
  }
  sql += ' ORDER BY created_at DESC';

  const tasks = db.prepare(sql).all(...params);
  res.json(tasks);
});

router.get('/:id', (req, res) => {
  const task = db.prepare('SELECT * FROM tasks WHERE id = ?').get(req.params.id);
  if (!task) return res.status(404).json({ error: '任务不存在' });
  res.json(task);
});

router.post('/', (req, res) => {
  const { project_id, phase_id, title, description, assignee, status, priority, start_date, due_date } = req.body;
  const id = uuidv4();
  const now = new Date().toISOString();

  db.prepare(`
    INSERT INTO tasks (id, project_id, phase_id, title, description, assignee, status, priority, start_date, due_date, created_at, updated_at)
    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
  `).run(id, project_id, phase_id || null, title, description || '', assignee || '', status || 'todo', priority || 'normal', start_date || null, due_date || null, now, now);

  const task = db.prepare('SELECT * FROM tasks WHERE id = ?').get(id);
  res.status(201).json(task);
});

router.put('/:id', (req, res) => {
  const existing = db.prepare('SELECT * FROM tasks WHERE id = ?').get(req.params.id);
  if (!existing) return res.status(404).json({ error: '任务不存在' });

  const { title, description, assignee, status, priority, start_date, due_date, phase_id } = req.body;
  const now = new Date().toISOString();
  const completedAt = status === 'done' && existing.status !== 'done' ? now : existing.completed_at;

  db.prepare(`
    UPDATE tasks SET
      title = ?, description = ?, assignee = ?, status = ?, priority = ?,
      start_date = ?, due_date = ?, phase_id = ?, completed_at = ?, updated_at = ?
    WHERE id = ?
  `).run(
    title || existing.title,
    description !== undefined ? description : existing.description,
    assignee !== undefined ? assignee : existing.assignee,
    status || existing.status,
    priority || existing.priority,
    start_date !== undefined ? start_date : existing.start_date,
    due_date !== undefined ? due_date : existing.due_date,
    phase_id !== undefined ? phase_id : existing.phase_id,
    completedAt,
    now,
    req.params.id
  );

  const task = db.prepare('SELECT * FROM tasks WHERE id = ?').get(req.params.id);
  res.json(task);
});

router.delete('/:id', (req, res) => {
  const existing = db.prepare('SELECT * FROM tasks WHERE id = ?').get(req.params.id);
  if (!existing) return res.status(404).json({ error: '任务不存在' });
  db.prepare('DELETE FROM tasks WHERE id = ?').run(req.params.id);
  res.json({ success: true });
});

module.exports = router;