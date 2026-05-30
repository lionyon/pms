const express = require('express');
const { v4: uuidv4 } = require('uuid');
const db = require('../db');

const router = express.Router();

router.get('/project/:projectId', (req, res) => {
  const milestones = db.prepare('SELECT * FROM milestones WHERE project_id = ? ORDER BY target_date').all(req.params.projectId);
  res.json(milestones);
});

router.get('/:id', (req, res) => {
  const milestone = db.prepare('SELECT * FROM milestones WHERE id = ?').get(req.params.id);
  if (!milestone) return res.status(404).json({ error: '里程碑不存在' });
  res.json(milestone);
});

router.post('/', (req, res) => {
  const { project_id, name, description, target_date, status } = req.body;
  const id = uuidv4();
  const now = new Date().toISOString();

  db.prepare('INSERT INTO milestones (id, project_id, name, description, target_date, status, created_at) VALUES (?, ?, ?, ?, ?, ?, ?)')
    .run(id, project_id, name, description || '', target_date, status || 'pending', now);

  const milestone = db.prepare('SELECT * FROM milestones WHERE id = ?').get(id);
  res.status(201).json(milestone);
});

router.put('/:id', (req, res) => {
  const existing = db.prepare('SELECT * FROM milestones WHERE id = ?').get(req.params.id);
  if (!existing) return res.status(404).json({ error: '里程碑不存在' });

  const { name, description, target_date, actual_date, status } = req.body;

  db.prepare('UPDATE milestones SET name = ?, description = ?, target_date = ?, actual_date = ?, status = ? WHERE id = ?')
    .run(
      name || existing.name,
      description !== undefined ? description : existing.description,
      target_date || existing.target_date,
      actual_date !== undefined ? actual_date : existing.actual_date,
      status || existing.status,
      req.params.id
    );

  const milestone = db.prepare('SELECT * FROM milestones WHERE id = ?').get(req.params.id);
  res.json(milestone);
});

router.delete('/:id', (req, res) => {
  const existing = db.prepare('SELECT * FROM milestones WHERE id = ?').get(req.params.id);
  if (!existing) return res.status(404).json({ error: '里程碑不存在' });
  db.prepare('DELETE FROM milestones WHERE id = ?').run(req.params.id);
  res.json({ success: true });
});

module.exports = router;