const express = require('express');
const { v4: uuidv4 } = require('uuid');
const db = require('../db');

const router = express.Router();

router.get('/project/:projectId', (req, res) => {
  const checks = db.prepare('SELECT * FROM quality_checks WHERE project_id = ? ORDER BY created_at DESC').all(req.params.projectId);
  res.json(checks);
});

router.get('/:id', (req, res) => {
  const check = db.prepare('SELECT * FROM quality_checks WHERE id = ?').get(req.params.id);
  if (!check) return res.status(404).json({ error: '质检项不存在' });
  res.json(check);
});

router.post('/', (req, res) => {
  const { project_id, check_item, check_type, standard, result, status, checked_by, check_date } = req.body;
  const id = uuidv4();
  const now = new Date().toISOString();

  db.prepare('INSERT INTO quality_checks (id, project_id, check_item, check_type, standard, result, status, checked_by, check_date, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)')
    .run(id, project_id, check_item, check_type || 'incoming', standard || '', result || '', status || 'pending', checked_by || '', check_date || null, now);

  const check = db.prepare('SELECT * FROM quality_checks WHERE id = ?').get(id);
  res.status(201).json(check);
});

router.put('/:id', (req, res) => {
  const existing = db.prepare('SELECT * FROM quality_checks WHERE id = ?').get(req.params.id);
  if (!existing) return res.status(404).json({ error: '质检项不存在' });

  const { check_item, check_type, standard, result, status, checked_by, check_date } = req.body;

  db.prepare('UPDATE quality_checks SET check_item = ?, check_type = ?, standard = ?, result = ?, status = ?, checked_by = ?, check_date = ? WHERE id = ?')
    .run(
      check_item || existing.check_item, check_type || existing.check_type,
      standard !== undefined ? standard : existing.standard,
      result !== undefined ? result : existing.result,
      status || existing.status, checked_by !== undefined ? checked_by : existing.checked_by,
      check_date !== undefined ? check_date : existing.check_date,
      req.params.id
    );

  const check = db.prepare('SELECT * FROM quality_checks WHERE id = ?').get(req.params.id);
  res.json(check);
});

router.delete('/:id', (req, res) => {
  const existing = db.prepare('SELECT * FROM quality_checks WHERE id = ?').get(req.params.id);
  if (!existing) return res.status(404).json({ error: '质检项不存在' });
  db.prepare('DELETE FROM quality_checks WHERE id = ?').run(req.params.id);
  res.json({ success: true });
});

module.exports = router;