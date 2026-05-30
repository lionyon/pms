const express = require('express');
const { v4: uuidv4 } = require('uuid');
const db = require('../db');

const router = express.Router();

router.get('/', (req, res) => {
  const suppliers = db.prepare('SELECT * FROM suppliers ORDER BY created_at DESC').all();
  res.json(suppliers);
});

router.get('/:id', (req, res) => {
  const supplier = db.prepare('SELECT * FROM suppliers WHERE id = ?').get(req.params.id);
  if (!supplier) return res.status(404).json({ error: '供应商不存在' });

  const projects = db.prepare(`
    SELECT p.*, ps.role FROM projects p
    JOIN project_suppliers ps ON p.id = ps.project_id
    WHERE ps.supplier_id = ?
  `).all(req.params.id);

  res.json({ ...supplier, projects });
});

router.post('/', (req, res) => {
  const { name, code, contact_person, contact_phone, contact_email, address, qualification, status } = req.body;
  const id = uuidv4();
  const now = new Date().toISOString();

  db.prepare('INSERT INTO suppliers (id, name, code, contact_person, contact_phone, contact_email, address, qualification, status, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)')
    .run(id, name, code, contact_person || '', contact_phone || '', contact_email || '', address || '', qualification || '', status || 'active', now, now);

  const supplier = db.prepare('SELECT * FROM suppliers WHERE id = ?').get(id);
  res.status(201).json(supplier);
});

router.put('/:id', (req, res) => {
  const existing = db.prepare('SELECT * FROM suppliers WHERE id = ?').get(req.params.id);
  if (!existing) return res.status(404).json({ error: '供应商不存在' });

  const { name, code, contact_person, contact_phone, contact_email, address, qualification, status } = req.body;
  const now = new Date().toISOString();

  db.prepare('UPDATE suppliers SET name = ?, code = ?, contact_person = ?, contact_phone = ?, contact_email = ?, address = ?, qualification = ?, status = ?, updated_at = ? WHERE id = ?')
    .run(
      name || existing.name, code || existing.code,
      contact_person !== undefined ? contact_person : existing.contact_person,
      contact_phone !== undefined ? contact_phone : existing.contact_phone,
      contact_email !== undefined ? contact_email : existing.contact_email,
      address !== undefined ? address : existing.address,
      qualification !== undefined ? qualification : existing.qualification,
      status || existing.status, now, req.params.id
    );

  const supplier = db.prepare('SELECT * FROM suppliers WHERE id = ?').get(req.params.id);
  res.json(supplier);
});

router.delete('/:id', (req, res) => {
  const existing = db.prepare('SELECT * FROM suppliers WHERE id = ?').get(req.params.id);
  if (!existing) return res.status(404).json({ error: '供应商不存在' });
  db.prepare('DELETE FROM suppliers WHERE id = ?').run(req.params.id);
  res.json({ success: true });
});

router.post('/link', (req, res) => {
  const { project_id, supplier_id, role } = req.body;
  const id = uuidv4();
  const now = new Date().toISOString();

  const existing = db.prepare('SELECT * FROM project_suppliers WHERE project_id = ? AND supplier_id = ?').get(project_id, supplier_id);
  if (existing) return res.json({ message: '已关联', data: existing });

  db.prepare('INSERT INTO project_suppliers (id, project_id, supplier_id, role, created_at) VALUES (?, ?, ?, ?, ?)')
    .run(id, project_id, supplier_id, role || '', now);

  res.status(201).json({ id, project_id, supplier_id, role });
});

router.delete('/link/:projectId/:supplierId', (req, res) => {
  db.prepare('DELETE FROM project_suppliers WHERE project_id = ? AND supplier_id = ?')
    .run(req.params.projectId, req.params.supplierId);
  res.json({ success: true });
});

module.exports = router;