const db = require('../../database');
const { v4: uuidv4 } = require('uuid');

function findByProject(projectId) {
  return db.prepare(`
    SELECT * FROM documents WHERE project_id = ? ORDER BY created_at DESC
  `).all(projectId);
}

function findById(id) {
  return db.prepare('SELECT * FROM documents WHERE id = ?').get(id);
}

function create(data) {
  const id = uuidv4();
  const now = new Date().toISOString();
  db.prepare(`
    INSERT INTO documents (id, project_id, name, doc_type, file_url, version, status, uploaded_by, remarks, created_at, updated_at)
    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
  `).run(
    id, data.project_id, data.name, data.doc_type || '其他', data.file_url || '',
    data.version || '1.0', data.status || 'draft', data.uploaded_by || '',
    data.remarks || '', now, now
  );
  return findById(id);
}

function update(id, data) {
  const existing = findById(id);
  if (!existing) return null;

  const fields = [];
  const params = [];

  const updatableFields = ['name', 'doc_type', 'file_url', 'version', 'status', 'uploaded_by', 'remarks'];
  for (const field of updatableFields) {
    if (data[field] !== undefined) {
      fields.push(`${field} = ?`);
      params.push(data[field]);
    }
  }

  if (fields.length === 0) return existing;

  fields.push('updated_at = ?');
  params.push(new Date().toISOString());
  params.push(id);
  db.prepare(`UPDATE documents SET ${fields.join(', ')} WHERE id = ?`).run(...params);

  return findById(id);
}

function deleteDocument(id) {
  const existing = findById(id);
  if (!existing) return null;
  db.prepare('DELETE FROM documents WHERE id = ?').run(id);
  return existing;
}

module.exports = { findByProject, findById, create, update, delete: deleteDocument };