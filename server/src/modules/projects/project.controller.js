const service = require('./project.service');
const ApiResponse = require('../../utils/response');

class ProjectController {
  async list(req, res, next) {
    try {
      const { rows, total } = await service.list(req.query);
      res.json(ApiResponse.paginated(rows, total, req.query.page, req.query.pageSize));
    } catch (err) { next(err); }
  }

  async getById(req, res, next) {
    try {
      const project = await service.getById(req.params.id);
      res.json(ApiResponse.success(project));
    } catch (err) { next(err); }
  }

  async getDetailed(req, res, next) {
    try {
      const project = await service.getDetailed(req.params.id);
      res.json(ApiResponse.success(project));
    } catch (err) { next(err); }
  }

  async create(req, res, next) {
    try {
      const project = await service.create(req.body, req.user?.id);
      res.status(201).json(ApiResponse.created(project));
    } catch (err) { next(err); }
  }

  async update(req, res, next) {
    try {
      const project = await service.update(req.params.id, req.body, req.user?.id);
      res.json(ApiResponse.success(project, '更新成功'));
    } catch (err) { next(err); }
  }

  async delete(req, res, next) {
    try {
      await service.delete(req.params.id);
      res.json(ApiResponse.noContent('删除成功'));
    } catch (err) { next(err); }
  }

  async getStats(req, res, next) {
    try {
      const stats = await service.getStats(req.params.id);
      res.json(ApiResponse.success(stats));
    } catch (err) { next(err); }
  }
}

module.exports = new ProjectController();