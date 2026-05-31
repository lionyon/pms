const db = require('../../database');
const { v4: uuidv4 } = require('uuid');

function findByProject(projectId, options = {}) {
  const {
    status, priority, phase_id, assignee, search,
    page: rawPage = 1, pageSize: rawPageSize = 20, sortBy = 'created_at', sortOrder = 'DESC',
  } = options;
  const page = Number(rawPage) || 1;
  const pageSize = Number(rawPageSize) || 20;

  const allowedSortColumns = ['created_at', 'updated_at', 'due_date', 'priority', 'status', 'title'];
  const sortColumn = allowedSortColumns.includes(sortBy) ? sortBy : 'created_at';
  const order = sortOrder.toUpperCase() === 'ASC' ? 'ASC' : 'DESC';

  let whereClause = 'WHERE t.project_id = ?';
  const params = [projectId];

  if (status) {
    whereClause += ' AND t.status = ?';
    params.push(status);
  }
  if (priority) {
    whereClause += ' AND t.priority = ?';
    params.push(priority);
  }
  if (phase_id) {
    whereClause += ' AND t.phase_id = ?';
    params.push(phase_id);
  }
  if (assignee) {
    whereClause += ' AND t.assignee = ?';
    params.push(assignee);
  }
  if (search) {
    whereClause += ' AND (t.title LIKE ? OR t.description LIKE ?)';
    params.push(`%${search}%`, `%${search}%`);
  }

  const countSql = `SELECT COUNT(*) as total FROM tasks t ${whereClause}`;
  const { total } = db.prepare(countSql).get(...params);

  const sql = `
    SELECT t.*, p.name as phase_name
    FROM tasks t
    LEFT JOIN phases p ON t.phase_id = p.id
    ${whereClause}
    ORDER BY ${sortColumn} ${order}
    LIMIT ? OFFSET ?
  `;
  params.push(pageSize, (page - 1) * pageSize);
  const rows = db.prepare(sql).all(...params);

  return { rows, total };
}

function findById(id) {
  return db.prepare(`
    SELECT t.*, p.name as phase_name
    FROM tasks t
    LEFT JOIN phases p ON t.phase_id = p.id
    WHERE t.id = ?
  `).get(id);
}

function create(data) {
  const id = uuidv4();
  const now = new Date().toISOString();
  db.prepare(`
    INSERT INTO tasks (id, project_id, phase_id, title, description, assignee, reviewer,
      status, priority, start_date, due_date, estimated_hours, actual_hours, tags, created_by, created_at, updated_at)
    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
  `).run(
    id, data.project_id, data.phase_id || null, data.title, data.description || '',
    data.assignee || '', data.reviewer || '', data.status || 'todo', data.priority || 'normal',
    data.start_date || null, data.due_date || null, data.estimated_hours || 0,
    data.actual_hours || 0, data.tags || '', data.created_by || '', now, now
  );
  return findById(id);
}

function update(id, data) {
  const existing = findById(id);
  if (!existing) return null;

  const fields = [];
  const params = [];

  const updatableFields = [
    'phase_id', 'title', 'description', 'assignee', 'reviewer',
    'status', 'priority', 'start_date', 'due_date', 'estimated_hours', 'actual_hours', 'tags',
  ];

  for (const field of updatableFields) {
    if (data[field] !== undefined) {
      fields.push(`${field} = ?`);
      params.push(data[field]);
    }
  }

  if (data.status === 'done' && existing.status !== 'done') {
    fields.push('completed_at = ?');
    params.push(new Date().toISOString());
  }

  if (data.status && data.status !== 'done') {
    fields.push('completed_at = NULL');
  }

  if (fields.length === 0) return existing;

  fields.push('updated_at = ?');
  params.push(new Date().toISOString());

  if (data.updated_by) {
    fields.push('updated_by = ?');
    params.push(data.updated_by);
  }

  params.push(id);
  db.prepare(`UPDATE tasks SET ${fields.join(', ')} WHERE id = ?`).run(...params);

  return findById(id);
}

function deleteTask(id) {
  const existing = findById(id);
  if (!existing) return null;
  db.prepare('DELETE FROM tasks WHERE id = ?').run(id);
  return existing;
}

function getSummary(projectId) {
  const rows = db.prepare(`
    SELECT status, COUNT(*) as count
    FROM tasks
    WHERE project_id = ?
    GROUP BY status
  `).all(projectId);

  return rows;
}

module.exports = { findByProject, findById, create, update, delete: deleteTask, getSummary };