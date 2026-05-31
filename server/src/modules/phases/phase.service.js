const repo = require('./phase.repository');
const { NotFoundError } = require('../../utils/errors');

class PhaseService {
  listByProject(projectId) { return repo.findByProject(projectId); }
  getById(id) { const p = repo.findById(id); if (!p) throw new NotFoundError('阶段不存在'); return p; }
  create(data) { return repo.create(data); }
  update(id, data) { const p = repo.update(id, data); if (!p) throw new NotFoundError('阶段不存在'); return p; }
  delete(id) { const ok = repo.delete(id); if (!ok) throw new NotFoundError('阶段不存在'); }
  initPhases(projectId) { return repo.initPhases(projectId); }
}

module.exports = new PhaseService();