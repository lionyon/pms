const express = require('express');
const { v4: uuidv4 } = require('uuid');
const db = require('../db');

const router = express.Router();

router.get('/project/:projectId', (req, res) => {
  const phases = db.prepare('SELECT * FROM phases WHERE project_id = ? ORDER BY phase_order').all(req.params.projectId);
  res.json(phases);
});

router.get('/:id', (req, res) => {
  const phase = db.prepare('SELECT * FROM phases WHERE id = ?').get(req.params.id);
  if (!phase) return res.status(404).json({ error: '阶段不存在' });
  res.json(phase);
});

router.post('/', (req, res) => {
  const { project_id, name, phase_order, description, status, start_date, end_date } = req.body;
  const id = uuidv4();
  const now = new Date().toISOString();

  db.prepare(`
    INSERT INTO phases (id, project_id, name, phase_order, description, status, start_date, end_date, created_at)
    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
  `).run(id, project_id, name, phase_order, description || '', status || 'pending', start_date || null, end_date || null, now);

  const phase = db.prepare('SELECT * FROM phases WHERE id = ?').get(id);
  res.status(201).json(phase);
});

router.put('/:id', (req, res) => {
  const existing = db.prepare('SELECT * FROM phases WHERE id = ?').get(req.params.id);
  if (!existing) return res.status(404).json({ error: '阶段不存在' });

  const { name, description, status, start_date, end_date, actual_start_date, actual_end_date } = req.body;

  db.prepare(`
    UPDATE phases SET
      name = ?, description = ?, status = ?, start_date = ?, end_date = ?,
      actual_start_date = ?, actual_end_date = ?
    WHERE id = ?
  `).run(
    name || existing.name,
    description !== undefined ? description : existing.description,
    status || existing.status,
    start_date !== undefined ? start_date : existing.start_date,
    end_date !== undefined ? end_date : existing.end_date,
    actual_start_date !== undefined ? actual_start_date : existing.actual_start_date,
    actual_end_date !== undefined ? actual_end_date : existing.actual_end_date,
    req.params.id
  );

  const phase = db.prepare('SELECT * FROM phases WHERE id = ?').get(req.params.id);
  res.json(phase);
});

router.delete('/:id', (req, res) => {
  const existing = db.prepare('SELECT * FROM phases WHERE id = ?').get(req.params.id);
  if (!existing) return res.status(404).json({ error: '阶段不存在' });
  db.prepare('DELETE FROM phases WHERE id = ?').run(req.params.id);
  res.json({ success: true });
});

router.post('/init/:projectId', (req, res) => {
  const projectId = req.params.projectId;
  const existing = db.prepare('SELECT COUNT(*) as count FROM phases WHERE project_id = ?').get(projectId);
  if (existing.count > 0) {
    return res.json({ message: '阶段已初始化' });
  }

  const defaultPhases = [
    { name: '概念设计', order: 1, description: '产品概念设计、可行性分析、技术方案评审' },
    { name: '详细设计', order: 2, description: '3D建模、图纸设计、BOM编制、DFMEA分析' },
    { name: '样件试制', order: 3, description: '原型样件制作、模具开发、工装准备' },
    { name: '试验验证', order: 4, description: 'DV试验、PV试验、可靠性测试、性能验证' },
    { name: '小批量试产', order: 5, description: '产线调试、小批量试产、过程能力验证' },
    { name: '量产准备', order: 6, description: 'PPAP提交、客户批准、量产条件确认' },
    { name: '量产交付', order: 7, description: '正式量产、持续交付、售后支持' },
  ];

  const insert = db.prepare('INSERT INTO phases (id, project_id, name, phase_order, description, status, created_at) VALUES (?, ?, ?, ?, ?, ?, ?)');
  const now = new Date().toISOString();

  const transaction = db.transaction(() => {
    for (const phase of defaultPhases) {
      insert.run(uuidv4(), projectId, phase.name, phase.order, phase.description, 'pending', now);
    }
  });
  transaction();

  const phases = db.prepare('SELECT * FROM phases WHERE project_id = ? ORDER BY phase_order').all(projectId);
  res.status(201).json(phases);
});

module.exports = router;