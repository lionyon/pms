const express = require('express');
const { v4: uuidv4 } = require('uuid');
const db = require('../db');

const router = express.Router();

router.get('/project/:projectId', (req, res) => {
  const docs = db.prepare('SELECT * FROM documents WHERE project_id = ? ORDER BY created_at DESC').all(req.params.projectId);
  res.json(docs);
});

router.get('/:id', (req, res) => {
  const doc = db.prepare('SELECT * FROM documents WHERE id = ?').get(req.params.id);
  if (!doc) return res.status(404).json({ error: '文档不存在' });
  res.json(doc);
});

router.post('/', (req, res) => {
  const { project_id, name, doc_type, file_url, version, status, uploaded_by } = req.body;
  const id = uuidv4();
  const now = new Date().toISOString();

  db.prepare('INSERT INTO documents (id, project_id, name, doc_type, file_url, version, status, uploaded_by, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)')
    .run(id, project_id, name, doc_type || '', file_url || '', version || '1.0', status || 'draft', uploaded_by || '', now, now);

  const doc = db.prepare('SELECT * FROM documents WHERE id = ?').get(id);
  res.status(201).json(doc);
});

router.put('/:id', (req, res) => {
  const existing = db.prepare('SELECT * FROM documents WHERE id = ?').get(req.params.id);
  if (!existing) return res.status(404).json({ error: '文档不存在' });

  const { name, doc_type, file_url, version, status } = req.body;
  const now = new Date().toISOString();

  db.prepare('UPDATE documents SET name = ?, doc_type = ?, file_url = ?, version = ?, status = ?, updated_at = ? WHERE id = ?')
    .run(
      name || existing.name, doc_type !== undefined ? doc_type : existing.doc_type,
      file_url !== undefined ? file_url : existing.file_url,
      version || existing.version, status || existing.status, now, req.params.id
    );

  const doc = db.prepare('SELECT * FROM documents WHERE id = ?').get(req.params.id);
  res.json(doc);
});

router.delete('/:id', (req, res) => {
  const existing = db.prepare('SELECT * FROM documents WHERE id = ?').get(req.params.id);
  if (!existing) return res.status(404).json({ error: '文档不存在' });
  db.prepare('DELETE FROM documents WHERE id = ?').run(req.params.id);
  res.json({ success: true });
});

module.exports = router;