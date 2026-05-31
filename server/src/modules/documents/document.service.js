const documentRepo = require('./document.repository');
const { NotFoundError } = require('../../utils/errors');

function list(projectId) {
  return documentRepo.findByProject(projectId);
}

function getById(id) {
  const document = documentRepo.findById(id);
  if (!document) throw new NotFoundError('文档不存在');
  return document;
}

function create(data) {
  return documentRepo.create(data);
}

function update(id, data) {
  const document = documentRepo.update(id, data);
  if (!document) throw new NotFoundError('文档不存在');
  return document;
}

function remove(id) {
  const document = documentRepo.delete(id);
  if (!document) throw new NotFoundError('文档不存在');
  return document;
}

module.exports = { list, getById, create, update, remove };