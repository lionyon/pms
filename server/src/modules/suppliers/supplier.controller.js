const ApiResponse = require('../../utils/response');
const supplierService = require('./supplier.service');

function list(req, res, next) {
  try {
    const options = {
      search: req.query.search,
      status: req.query.status,
      page: parseInt(req.query.page, 10) || 1,
      pageSize: parseInt(req.query.pageSize, 10) || 20,
    };
    const { rows, total } = supplierService.list(options);
    res.json(ApiResponse.paginated(rows, total, options.page, options.pageSize));
  } catch (err) {
    next(err);
  }
}

function getById(req, res, next) {
  try {
    const supplier = supplierService.getById(req.params.id);
    res.json(ApiResponse.success(supplier));
  } catch (err) {
    next(err);
  }
}

function create(req, res, next) {
  try {
    const data = { ...req.body, created_by: req.user?.username || '' };
    const supplier = supplierService.create(data);
    res.status(201).json(ApiResponse.created(supplier));
  } catch (err) {
    next(err);
  }
}

function update(req, res, next) {
  try {
    const supplier = supplierService.update(req.params.id, req.body);
    res.json(ApiResponse.success(supplier, '更新成功'));
  } catch (err) {
    next(err);
  }
}

function remove(req, res, next) {
  try {
    supplierService.remove(req.params.id);
    res.json(ApiResponse.success(null, '删除成功'));
  } catch (err) {
    next(err);
  }
}

function link(req, res, next) {
  try {
    const { project_id, supplier_id, role } = req.body;
    const result = supplierService.linkProject(project_id, supplier_id, role);
    res.status(201).json(ApiResponse.created(result, '关联成功'));
  } catch (err) {
    next(err);
  }
}

function unlink(req, res, next) {
  try {
    const { projectId, supplierId } = req.params;
    supplierService.unlinkProject(projectId, supplierId);
    res.json(ApiResponse.success(null, '取消关联成功'));
  } catch (err) {
    next(err);
  }
}

function linkedProjects(req, res, next) {
  try {
    const projects = supplierService.getLinkedProjects(req.params.id);
    res.json(ApiResponse.success(projects));
  } catch (err) {
    next(err);
  }
}

module.exports = { list, getById, create, update, remove, link, unlink, linkedProjects };