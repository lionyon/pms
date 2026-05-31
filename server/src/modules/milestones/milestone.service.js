const milestoneRepo = require('./milestone.repository');
const { NotFoundError } = require('../../utils/errors');

function list(projectId) {
  return milestoneRepo.findByProject(projectId);
}

function getById(id) {
  const milestone = milestoneRepo.findById(id);
  if (!milestone) throw new NotFoundError('里程碑不存在');
  return milestone;
}

function create(data) {
  return milestoneRepo.create(data);
}

function update(id, data) {
  const milestone = milestoneRepo.update(id, data);
  if (!milestone) throw new NotFoundError('里程碑不存在');
  return milestone;
}

function remove(id) {
  const milestone = milestoneRepo.delete(id);
  if (!milestone) throw new NotFoundError('里程碑不存在');
  return milestone;
}

module.exports = { list, getById, create, update, remove };