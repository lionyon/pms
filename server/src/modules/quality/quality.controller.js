const ApiResponse = require('../../utils/response');
const qualityService = require('./quality.service');

function list(req, res, next) {
  try {
    const options = {
      page: parseInt(req.query.page, 10) || 1,
      pageSize: parseInt(req.query.pageSize, 10) || 20,
    };
    const { rows, total } = qualityService.list(req.params.projectId, options);
    res.json(ApiResponse.paginated(rows, total, options.page, options.pageSize));
  } catch (err) {
    next(err);
  }
}

function getById(req, res, next) {
  try {
    const check = qualityService.getById(req.params.id);
    res.json(ApiResponse.success(check));
  } catch (err) {
    next(err);
  }
}

function create(req, res, next) {
  try {
    const check = qualityService.create(req.body);
    res.status(201).json(ApiResponse.created(check));
  } catch (err) {
    next(err);
  }
}

function update(req, res, next) {
  try {
    const check = qualityService.update(req.params.id, req.body);
    res.json(ApiResponse.success(check, '更新成功'));
  } catch (err) {
    next(err);
  }
}

function remove(req, res, next) {
  try {
    qualityService.remove(req.params.id);
    res.json(ApiResponse.success(null, '删除成功'));
  } catch (err) {
    next(err);
  }
}

module.exports = { list, getById, create, update, remove };