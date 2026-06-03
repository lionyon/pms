const service = require('./phase.service');
const ApiResponse = require('../../utils/response');

class PhaseController {
  async list(req, res, next) {
    try { res.json(ApiResponse.success(await service.listByProject(req.params.projectId))); } catch (err) { next(err); }
  }
  async get(req, res, next) {
    try { res.json(ApiResponse.success(await service.getById(req.params.id))); } catch (err) { next(err); }
  }
  async create(req, res, next) {
    try { res.status(201).json(ApiResponse.created(await service.create(req.body))); } catch (err) { next(err); }
  }
  async update(req, res, next) {
    try { res.json(ApiResponse.success(await service.update(req.params.id, req.body))); } catch (err) { next(err); }
  }
  async delete(req, res, next) {
    try { await service.delete(req.params.id); res.json(ApiResponse.noContent('删除成功')); } catch (err) { next(err); }
  }
  async init(req, res, next) {
    try { res.status(201).json(ApiResponse.created(await service.initPhases(req.params.projectId))); } catch (err) { next(err); }
  }
}

module.exports = new PhaseController();