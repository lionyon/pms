const ApiResponse = require('../../utils/response');
const milestoneService = require('./milestone.service');

function list(req, res, next) {
  try {
    const milestones = milestoneService.list(req.params.projectId);
    res.json(ApiResponse.success(milestones));
  } catch (err) {
    next(err);
  }
}

function getById(req, res, next) {
  try {
    const milestone = milestoneService.getById(req.params.id);
    res.json(ApiResponse.success(milestone));
  } catch (err) {
    next(err);
  }
}

function create(req, res, next) {
  try {
    const milestone = milestoneService.create(req.body);
    res.status(201).json(ApiResponse.created(milestone));
  } catch (err) {
    next(err);
  }
}

function update(req, res, next) {
  try {
    const milestone = milestoneService.update(req.params.id, req.body);
    res.json(ApiResponse.success(milestone, '更新成功'));
  } catch (err) {
    next(err);
  }
}

function remove(req, res, next) {
  try {
    milestoneService.remove(req.params.id);
    res.json(ApiResponse.success(null, '删除成功'));
  } catch (err) {
    next(err);
  }
}

module.exports = { list, getById, create, update, remove };