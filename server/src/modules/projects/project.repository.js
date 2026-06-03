const db = require('../../database');
const { v4: uuidv4 } = require('uuid');

class ProjectRepository {
  findAll({ page, pageSize, status, priority, search, sortBy = 'created_at', sortOrder = 'desc' }) {
    const p = Number(page) || 1;
    const ps = Number(pageSize) || 20;
    const allowedSort = ['created_at', 'name', 'code', 'status', 'priority', 'progress', 'target_date'];
    const sort = allowedSort.includes(sortBy) ? sortBy : 'created_at';
    const order = sortOrder === 'asc' ? 'ASC' : 'DESC';

    let where = 'WHERE 1=1';
    const params = [];
    if (status) { where += ' AND status = ?'; params.push(status); }
    if (priority) { where += ' AND priority = ?'; params.push(priority); }
    if (search) {
      where += ' AND (name LIKE ? OR code LIKE ? OR vehicle_model LIKE ? OR part_category LIKE ? OR manager LIKE ?)';
      const s = `%${search}%`;
      params.push(s, s, s, s, s);
    }

    const count = db.prepare(`SELECT COUNT(*) as total FROM projects ${where}`).get(...params).total;
    const rows = db.prepare(`SELECT * FROM projects ${where} ORDER BY ${sort} ${order} LIMIT ? OFFSET ?`)
      .all(...params, ps, (p - 1) * ps);
    return { rows, total: count };
  }

  findById(id) {
    return db.prepare('SELECT * FROM projects WHERE id = ?').get(id);
  }

  findByCode(code) {
    return db.prepare('SELECT * FROM projects WHERE code = ?').get(code);
  }

  create(data) {
    const id = uuidv4();
    const now = new Date().toISOString();
    db.prepare(`INSERT INTO projects (id, name, code, description, vehicle_model, part_category, product_type, customer, status, priority, start_date, target_date, budget, manager, progress, created_by, created_at, updated_at) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)`)
      .run(id, data.name, data.code, data.description, data.vehicle_model, data.part_category, data.product_type, data.customer, data.status, data.priority, data.start_date, data.target_date, data.budget, data.manager, 0, data.created_by || '', now, now);
    return this.findById(id);
  }

  update(id, data) {
    const existing = this.findById(id);
    if (!existing) return null;
    const now = new Date().toISOString();
    const fields = ['name', 'code', 'description', 'vehicle_model', 'part_category', 'product_type', 'customer', 'status', 'priority', 'start_date', 'target_date', 'actual_end_date', 'budget', 'manager', 'progress', 'updated_by'];
    const sets = fields.filter(f => data[f] !== undefined).map(f => `${f} = ?`).join(', ');
    const values = fields.filter(f => data[f] !== undefined).map(f => data[f]);
    if (sets.length === 0) return existing;
    db.prepare(`UPDATE projects SET ${sets}, updated_at = ? WHERE id = ?`).run(...values, now, id);
    return this.findById(id);
  }

  delete(id) {
    const existing = this.findById(id);
    if (!existing) return false;
    db.prepare('DELETE FROM projects WHERE id = ?').run(id);
    return true;
  }

  getDetailed(id) {
    const project = this.findById(id);
    if (!project) return null;
    project.phases = db.prepare('SELECT * FROM phases WHERE project_id = ? ORDER BY phase_order').all(id);
    project.tasks = db.prepare('SELECT * FROM tasks WHERE project_id = ? ORDER BY created_at DESC').all(id);
    project.milestones = db.prepare('SELECT * FROM milestones WHERE project_id = ? ORDER BY target_date').all(id);
    project.documents = db.prepare('SELECT * FROM documents WHERE project_id = ? ORDER BY created_at DESC').all(id);
    project.qualityChecks = db.prepare('SELECT * FROM quality_checks WHERE project_id = ? ORDER BY created_at DESC').all(id);
    project.issues = db.prepare('SELECT * FROM issues WHERE project_id = ? ORDER BY created_at DESC').all(id);
    const supplierLinks = db.prepare('SELECT supplier_id, role FROM project_suppliers WHERE project_id = ?').all(id);
    project.suppliers = supplierLinks.map(l => {
      const s = db.prepare('SELECT * FROM suppliers WHERE id = ?').get(l.supplier_id);
      return s ? { ...s, role: l.role } : null;
    }).filter(Boolean);
    return project;
  }

  getStats(id) {
    const tasks = db.prepare(`SELECT COUNT(*) as total, SUM(CASE WHEN status = 'done' THEN 1 ELSE 0 END) as done FROM tasks WHERE project_id = ?`).get(id);
    const issues = db.prepare(`SELECT COUNT(*) as total, SUM(CASE WHEN status = 'open' THEN 1 ELSE 0 END) as open FROM issues WHERE project_id = ?`).get(id);
    const milestones = db.prepare(`SELECT COUNT(*) as total, SUM(CASE WHEN status = 'completed' THEN 1 ELSE 0 END) as done FROM milestones WHERE project_id = ?`).get(id);
    return {
      totalTasks: tasks.total, completedTasks: tasks.done,
      totalIssues: issues.total, openIssues: issues.open,
      totalMilestones: milestones.total, completedMilestones: milestones.done,
    };
  }
}

module.exports = new ProjectRepository();