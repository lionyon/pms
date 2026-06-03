const db = require('../../database');
const { v4: uuidv4 } = require('uuid');

function findByProject(projectId, options = {}) {
  const { page: rawPage = 1, pageSize: rawPageSize = 20 } = options;
  const page = Number(rawPage) || 1;
  const pageSize = Number(rawPageSize) || 20;

  const countSql = 'SELECT COUNT(*) as total FROM quality_checks WHERE project_id = ?';
  const { total } = db.prepare(countSql).get(projectId);

  const sql = `
    SELECT qc.*, t.title as task_title
    FROM quality_checks qc
    LEFT JOIN tasks t ON qc.task_id = t.id
    WHERE qc.project_id = ?
    ORDER BY qc.created_at DESC
    LIMIT ? OFFSET ?
  `;
  const rows = db.prepare(sql).all(projectId, pageSize, (page - 1) * pageSize);

  return { rows, total };
}

function findById(id) {
  return db.prepare(`
    SELECT qc.*, t.title as task_title
    FROM quality_checks qc
    LEFT JOIN tasks t ON qc.task_id = t.id
    WHERE qc.id = ?
  `).get(id);
}

function create(data) {
  const id = uuidv4();
  const now = new Date().toISOString();
  db.prepare(`
    INSERT INTO quality_checks (id, project_id, task_id, check_item, check_type, standard,
      measurement_method, result, is_conforming, status, checked_by, check_date, remarks, created_at)
    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
  `).run(
    id, data.project_id, data.task_id || null, data.check_item, data.check_type || 'incoming',
    data.standard || '', data.measurement_method || '', data.result || '',
    data.is_conforming || 0, data.status || 'pending', data.checked_by || '',
    data.check_date || null, data.remarks || '', now
  );
  return findById(id);
}

function update(id, data) {
  const existing = findById(id);
  if (!existing) return null;

  const fields = [];
  const params = [];

  const updatableFields = [
    'task_id', 'check_item', 'check_type', 'standard', 'measurement_method',
    'result', 'is_conforming', 'status', 'checked_by', 'check_date', 'remarks',
  ];

  for (const field of updatableFields) {
    if (data[field] !== undefined) {
      fields.push(`${field} = ?`);
      params.push(data[field]);
    }
  }

  if (fields.length === 0) return existing;

  params.push(id);
  db.prepare(`UPDATE quality_checks SET ${fields.join(', ')} WHERE id = ?`).run(...params);

  return findById(id);
}

function deleteQualityCheck(id) {
  const existing = findById(id);
  if (!existing) return null;
  db.prepare('DELETE FROM quality_checks WHERE id = ?').run(id);
  return existing;
}

module.exports = { findByProject, findById, create, update, delete: deleteQualityCheck };