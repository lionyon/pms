const ApiResponse = require('../../utils/response');
const userService = require('./user.service');

function list(req, res, next) {
  try {
    const options = {
      search: req.query.search,
      role: req.query.role,
      status: req.query.status,
      page: parseInt(req.query.page, 10) || 1,
      pageSize: parseInt(req.query.pageSize, 10) || 20,
    };
    const { rows, total } = userService.list(options);
    res.json(ApiResponse.paginated(rows, total, options.page, options.pageSize));
  } catch (err) {
    next(err);
  }
}

function getById(req, res, next) {
  try {
    const user = userService.getById(req.params.id);
    res.json(ApiResponse.success(user));
  } catch (err) {
    next(err);
  }
}

function update(req, res, next) {
  try {
    const user = userService.update(req.params.id, req.body);
    res.json(ApiResponse.success(user, '更新成功'));
  } catch (err) {
    next(err);
  }
}

function updateStatus(req, res, next) {
  try {
    const user = userService.updateStatus(req.params.id, req.body.status, req.user?.id);
    res.json(ApiResponse.success(user, '状态更新成功'));
  } catch (err) {
    next(err);
  }
}

function profile(req, res, next) {
  try {
    const user = userService.getById(req.user.id);
    res.json(ApiResponse.success(user));
  } catch (err) {
    next(err);
  }
}

module.exports = { list, getById, update, updateStatus, profile };