const qualityRepo = require('./quality.repository');
const { NotFoundError } = require('../../utils/errors');

function list(projectId, options) {
  return qualityRepo.findByProject(projectId, options);
}

function getById(id) {
  const check = qualityRepo.findById(id);
  if (!check) throw new NotFoundError('质检记录不存在');
  return check;
}

function create(data) {
  return qualityRepo.create(data);
}

function update(id, data) {
  const check = qualityRepo.update(id, data);
  if (!check) throw new NotFoundError('质检记录不存在');
  return check;
}

function remove(id) {
  const check = qualityRepo.delete(id);
  if (!check) throw new NotFoundError('质检记录不存在');
  return check;
}

module.exports = { list, getById, create, update, remove };