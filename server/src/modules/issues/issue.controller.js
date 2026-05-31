const ApiResponse = require('../../utils/response');
const issueService = require('./issue.service');

function list(req, res, next) {
  try {
    const options = {
      status: req.query.status,
      severity: req.query.severity,
      page: parseInt(req.query.page, 10) || 1,
      pageSize: parseInt(req.query.pageSize, 10) || 20,
    };
    const { rows, total } = issueService.list(req.params.projectId, options);
    res.json(ApiResponse.paginated(rows, total, options.page, options.pageSize));
  } catch (err) {
    next(err);
  }
}

function getById(req, res, next) {
  try {
    const issue = issueService.getById(req.params.id);
    res.json(ApiResponse.success(issue));
  } catch (err) {
    next(err);
  }
}

function create(req, res, next) {
  try {
    const issue = issueService.create(req.body);
    res.status(201).json(ApiResponse.created(issue));
  } catch (err) {
    next(err);
  }
}

function update(req, res, next) {
  try {
    const issue = issueService.update(req.params.id, req.body);
    res.json(ApiResponse.success(issue, '更新成功'));
  } catch (err) {
    next(err);
  }
}

function remove(req, res, next) {
  try {
    issueService.remove(req.params.id);
    res.json(ApiResponse.success(null, '删除成功'));
  } catch (err) {
    next(err);
  }
}

module.exports = { list, getById, create, update, remove };