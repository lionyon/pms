const db = require('../../database');
const { v4: uuidv4 } = require('uuid');

function findByProject(projectId) {
  return db.prepare(`
    SELECT * FROM milestones WHERE project_id = ? ORDER BY target_date ASC
  `).all(projectId);
}

function findById(id) {
  return db.prepare('SELECT * FROM milestones WHERE id = ?').get(id);
}

function create(data) {
  const id = uuidv4();
  const now = new Date().toISOString();
  db.prepare(`
    INSERT INTO milestones (id, project_id, name, description, milestone_type, target_date, actual_date, status, created_at)
    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
  `).run(
    id, data.project_id, data.name, data.description || '', data.milestone_type || 'internal',
    data.target_date, data.actual_date || null, data.status || 'pending', now
  );
  return findById(id);
}

function update(id, data) {
  const existing = findById(id);
  if (!existing) return null;

  const fields = [];
  const params = [];

  const updatableFields = ['name', 'description', 'milestone_type', 'target_date', 'actual_date', 'status'];
  for (const field of updatableFields) {
    if (data[field] !== undefined) {
      fields.push(`${field} = ?`);
      params.push(data[field]);
    }
  }

  if (fields.length === 0) return existing;

  params.push(id);
  db.prepare(`UPDATE milestones SET ${fields.join(', ')} WHERE id = ?`).run(...params);

  return findById(id);
}

function deleteMilestone(id) {
  const existing = findById(id);
  if (!existing) return null;
  db.prepare('DELETE FROM milestones WHERE id = ?').run(id);
  return existing;
}

module.exports = { findByProject, findById, create, update, delete: deleteMilestone };