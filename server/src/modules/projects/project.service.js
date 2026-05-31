const repo = require('./project.repository');
const { NotFoundError, ConflictError } = require('../../utils/errors');

class ProjectService {
  list(query) {
    return repo.findAll(query);
  }

  getById(id) {
    const project = repo.findById(id);
    if (!project) throw new NotFoundError('项目不存在');
    return project;
  }

  getDetailed(id) {
    const project = repo.getDetailed(id);
    if (!project) throw new NotFoundError('项目不存在');
    return project;
  }

  create(data, userId) {
    const existing = repo.findByCode(data.code);
    if (existing) throw new ConflictError('项目编号已存在');
    return repo.create({ ...data, created_by: userId });
  }

  update(id, data, userId) {
    const project = repo.findById(id);
    if (!project) throw new NotFoundError('项目不存在');
    if (data.code && data.code !== project.code) {
      const dup = repo.findByCode(data.code);
      if (dup) throw new ConflictError('项目编号已存在');
    }
    const updateData = { ...data, updated_by: userId };
    if (data.status === 'completed') updateData.actual_end_date = new Date().toISOString().split('T')[0];
    return repo.update(id, updateData);
  }

  delete(id) {
    const result = repo.delete(id);
    if (!result) throw new NotFoundError('项目不存在');
  }

  getStats(id) {
    const project = repo.findById(id);
    if (!project) throw new NotFoundError('项目不存在');
    return repo.getStats(id);
  }
}

module.exports = new ProjectService();