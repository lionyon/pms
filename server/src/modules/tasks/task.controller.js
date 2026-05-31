const ApiResponse = require('../../utils/response');
const taskService = require('./task.service');

function list(req, res, next) {
  try {
    const { projectId } = req.params;
    const options = {
      status: req.query.status,
      priority: req.query.priority,
      phase_id: req.query.phase_id,
      assignee: req.query.assignee,
      search: req.query.search,
      page: parseInt(req.query.page, 10) || 1,
      pageSize: parseInt(req.query.pageSize, 10) || 20,
      sortBy: req.query.sortBy || 'created_at',
      sortOrder: req.query.sortOrder || 'DESC',
    };
    const { rows, total } = taskService.list(projectId, options);
    res.json(ApiResponse.paginated(rows, total, options.page, options.pageSize));
  } catch (err) {
    next(err);
  }
}

function getById(req, res, next) {
  try {
    const task = taskService.getById(req.params.id);
    res.json(ApiResponse.success(task));
  } catch (err) {
    next(err);
  }
}

function create(req, res, next) {
  try {
    const data = { ...req.body, created_by: req.user?.username || '' };
    const task = taskService.create(data);
    res.status(201).json(ApiResponse.created(task));
  } catch (err) {
    next(err);
  }
}

function update(req, res, next) {
  try {
    const data = { ...req.body, updated_by: req.user?.username || '' };
    const task = taskService.update(req.params.id, data);
    res.json(ApiResponse.success(task, '更新成功'));
  } catch (err) {
    next(err);
  }
}

function remove(req, res, next) {
  try {
    taskService.remove(req.params.id);
    res.json(ApiResponse.success(null, '删除成功'));
  } catch (err) {
    next(err);
  }
}

function getSummary(req, res, next) {
  try {
    const summary = taskService.getSummary(req.params.projectId);
    res.json(ApiResponse.success(summary));
  } catch (err) {
    next(err);
  }
}

module.exports = { list, getById, create, update, remove, getSummary };