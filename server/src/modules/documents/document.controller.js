const ApiResponse = require('../../utils/response');
const documentService = require('./document.service');

function list(req, res, next) {
  try {
    const documents = documentService.list(req.params.projectId);
    res.json(ApiResponse.success(documents));
  } catch (err) {
    next(err);
  }
}

function getById(req, res, next) {
  try {
    const document = documentService.getById(req.params.id);
    res.json(ApiResponse.success(document));
  } catch (err) {
    next(err);
  }
}

function create(req, res, next) {
  try {
    const document = documentService.create(req.body);
    res.status(201).json(ApiResponse.created(document));
  } catch (err) {
    next(err);
  }
}

function update(req, res, next) {
  try {
    const document = documentService.update(req.params.id, req.body);
    res.json(ApiResponse.success(document, '更新成功'));
  } catch (err) {
    next(err);
  }
}

function remove(req, res, next) {
  try {
    documentService.remove(req.params.id);
    res.json(ApiResponse.success(null, '删除成功'));
  } catch (err) {
    next(err);
  }
}

module.exports = { list, getById, create, update, remove };