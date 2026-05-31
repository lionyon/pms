const db = require('../../database');
const { v4: uuidv4 } = require('uuid');

function findByProject(projectId, options = {}) {
  const { status, severity, page: rawPage = 1, pageSize: rawPageSize = 20 } = options;
  const page = Number(rawPage) || 1;
  const pageSize = Number(rawPageSize) || 20;

  let countWhere = 'WHERE project_id = ?';
  let joinWhere = 'WHERE i.project_id = ?';
  const params = [projectId];
  const countParams = [projectId];

  if (status) {
    countWhere += ' AND status = ?';
    joinWhere += ' AND i.status = ?';
    params.push(status);
    countParams.push(status);
  }
  if (severity) {
    countWhere += ' AND severity = ?';
    joinWhere += ' AND i.severity = ?';
    params.push(severity);
    countParams.push(severity);
  }

  const countSql = `SELECT COUNT(*) as total FROM issues ${countWhere}`;
  const { total } = db.prepare(countSql).get(...countParams);

  const sql = `
    SELECT i.*, t.title as task_title
    FROM issues i
    LEFT JOIN tasks t ON i.task_id = t.id
    ${joinWhere}
    ORDER BY i.created_at DESC
    LIMIT ? OFFSET ?
  `;
  params.push(pageSize, (page - 1) * pageSize);
  const rows = db.prepare(sql).all(...params);

  return { rows, total };
}

function findById(id) {
  return db.prepare(`
    SELECT i.*, t.title as task_title
    FROM issues i
    LEFT JOIN tasks t ON i.task_id = t.id
    WHERE i.id = ?
  `).get(id);
}

function create(data) {
  const id = uuidv4();
  const now = new Date().toISOString();
  db.prepare(`
    INSERT INTO issues (id, project_id, task_id, title, description, root_cause, solution,
      severity, status, reported_by, assigned_to, created_at)
    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
  `).run(
    id, data.project_id, data.task_id || null, data.title, data.description || '',
    data.root_cause || '', data.solution || '', data.severity || 'normal',
    data.status || 'open', data.reported_by || '', data.assigned_to || '', now
  );
  return findById(id);
}

function update(id, data) {
  const existing = findById(id);
  if (!existing) return null;

  const fields = [];
  const params = [];

  const updatableFields = [
    'task_id', 'title', 'description', 'root_cause', 'solution',
    'severity', 'status', 'reported_by', 'assigned_to',
  ];

  for (const field of updatableFields) {
    if (data[field] !== undefined) {
      fields.push(`${field} = ?`);
      params.push(data[field]);
    }
  }

  if (data.status) {
    const now = new Date().toISOString();
    if (data.status === 'resolved' && existing.status !== 'resolved') {
      fields.push('resolved_at = ?');
      params.push(now);
    }
    if (data.status === 'closed' && existing.status !== 'closed') {
      fields.push('closed_at = ?');
      params.push(now);
    }
    if (data.status !== 'resolved') {
      fields.push('resolved_at = NULL');
    }
    if (data.status !== 'closed') {
      fields.push('closed_at = NULL');
    }
  }

  if (fields.length === 0) return existing;

  params.push(id);
  db.prepare(`UPDATE issues SET ${fields.join(', ')} WHERE id = ?`).run(...params);

  return findById(id);
}

function deleteIssue(id) {
  const existing = findById(id);
  if (!existing) return null;
  db.prepare('DELETE FROM issues WHERE id = ?').run(id);
  return existing;
}

module.exports = { findByProject, findById, create, update, delete: deleteIssue };