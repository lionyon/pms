const db = require('../../database');

function findAll(options = {}) {
  const { search, role, status, page: rawPage = 1, pageSize: rawPageSize = 20 } = options;
  const page = Number(rawPage) || 1;
  const pageSize = Number(rawPageSize) || 20;

  let whereClause = 'WHERE 1=1';
  const params = [];

  if (role) {
    whereClause += ' AND role = ?';
    params.push(role);
  }
  if (status) {
    whereClause += ' AND status = ?';
    params.push(status);
  }
  if (search) {
    whereClause += ' AND (username LIKE ? OR display_name LIKE ? OR email LIKE ?)';
    params.push(`%${search}%`, `%${search}%`, `%${search}%`);
  }

  const countSql = `SELECT COUNT(*) as total FROM users ${whereClause}`;
  const { total } = db.prepare(countSql).get(...params);

  const sql = `
    SELECT id, username, display_name, email, phone, role, department, avatar, status, last_login_at, created_at, updated_at
    FROM users ${whereClause}
    ORDER BY created_at DESC
    LIMIT ? OFFSET ?
  `;
  params.push(pageSize, (page - 1) * pageSize);
  const rows = db.prepare(sql).all(...params);

  return { rows, total };
}

function findById(id) {
  return db.prepare(`
    SELECT id, username, display_name, email, phone, role, department, avatar, status, last_login_at, created_at, updated_at
    FROM users WHERE id = ?
  `).get(id);
}

function update(id, data) {
  const existing = findById(id);
  if (!existing) return null;

  const fields = [];
  const params = [];

  const updatableFields = ['display_name', 'email', 'phone', 'department', 'role', 'status'];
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
  db.prepare(`UPDATE users SET ${fields.join(', ')} WHERE id = ?`).run(...params);

  return findById(id);
}

function updateStatus(id, status) {
  const existing = findById(id);
  if (!existing) return null;

  db.prepare('UPDATE users SET status = ?, updated_at = ? WHERE id = ?')
    .run(status, new Date().toISOString(), id);

  return findById(id);
}

module.exports = { findAll, findById, update, updateStatus };