const db = require('../../database');
const { v4: uuidv4 } = require('uuid');

function findAll(options = {}) {
  const { search, page: rawPage = 1, pageSize: rawPageSize = 20, status } = options;
  const page = Number(rawPage) || 1;
  const pageSize = Number(rawPageSize) || 20;

  let whereClause = 'WHERE 1=1';
  const params = [];

  if (status) {
    whereClause += ' AND status = ?';
    params.push(status);
  }
  if (search) {
    whereClause += ' AND (name LIKE ? OR code LIKE ? OR contact_person LIKE ?)';
    params.push(`%${search}%`, `%${search}%`, `%${search}%`);
  }

  const countSql = `SELECT COUNT(*) as total FROM suppliers ${whereClause}`;
  const { total } = db.prepare(countSql).get(...params);

  const sql = `SELECT * FROM suppliers ${whereClause} ORDER BY created_at DESC LIMIT ? OFFSET ?`;
  params.push(pageSize, (page - 1) * pageSize);
  const rows = db.prepare(sql).all(...params);

  return { rows, total };
}

function findById(id) {
  return db.prepare('SELECT * FROM suppliers WHERE id = ?').get(id);
}

function findByCode(code) {
  return db.prepare('SELECT * FROM suppliers WHERE code = ?').get(code);
}

function create(data) {
  const id = uuidv4();
  const now = new Date().toISOString();
  db.prepare(`
    INSERT INTO suppliers (id, name, code, contact_person, contact_phone, contact_email, address,
      qualification, scope, status, created_by, created_at, updated_at)
    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
  `).run(
    id, data.name, data.code, data.contact_person || '', data.contact_phone || '',
    data.contact_email || '', data.address || '', data.qualification || '',
    data.scope || '', data.status || 'active', data.created_by || '', now, now
  );
  return findById(id);
}

function update(id, data) {
  const existing = findById(id);
  if (!existing) return null;

  const fields = [];
  const params = [];

  const updatableFields = [
    'name', 'code', 'contact_person', 'contact_phone', 'contact_email',
    'address', 'qualification', 'scope', 'status',
  ];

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
  db.prepare(`UPDATE suppliers SET ${fields.join(', ')} WHERE id = ?`).run(...params);

  return findById(id);
}

function deleteSupplier(id) {
  const existing = findById(id);
  if (!existing) return null;
  db.prepare('DELETE FROM suppliers WHERE id = ?').run(id);
  return existing;
}

function linkProject(projectId, supplierId, role) {
  const existing = db.prepare(
    'SELECT * FROM project_suppliers WHERE project_id = ? AND supplier_id = ?'
  ).get(projectId, supplierId);

  if (existing) return existing;

  const id = uuidv4();
  db.prepare(
    'INSERT INTO project_suppliers (id, project_id, supplier_id, role) VALUES (?, ?, ?, ?)'
  ).run(id, projectId, supplierId, role || '');

  return { id, project_id: projectId, supplier_id: supplierId, role: role || '' };
}

function unlinkProject(projectId, supplierId) {
  const existing = db.prepare(
    'SELECT * FROM project_suppliers WHERE project_id = ? AND supplier_id = ?'
  ).get(projectId, supplierId);

  if (!existing) return null;

  db.prepare(
    'DELETE FROM project_suppliers WHERE project_id = ? AND supplier_id = ?'
  ).run(projectId, supplierId);

  return existing;
}

function getLinkedProjects(supplierId) {
  return db.prepare(`
    SELECT ps.*, p.name as project_name, p.code as project_code, p.status as project_status
    FROM project_suppliers ps
    JOIN projects p ON ps.project_id = p.id
    WHERE ps.supplier_id = ?
    ORDER BY ps.created_at DESC
  `).all(supplierId);
}

module.exports = {
  findAll, findById, findByCode, create, update,
  delete: deleteSupplier, linkProject, unlinkProject, getLinkedProjects,
};