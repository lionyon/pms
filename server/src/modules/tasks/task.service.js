const taskRepo = require('./task.repository');
const { NotFoundError } = require('../../utils/errors');

function list(projectId, options) {
  return taskRepo.findByProject(projectId, options);
}

function getById(id) {
  const task = taskRepo.findById(id);
  if (!task) throw new NotFoundError('任务不存在');
  return task;
}

function create(data) {
  return taskRepo.create(data);
}

function update(id, data) {
  const task = taskRepo.update(id, data);
  if (!task) throw new NotFoundError('任务不存在');
  return task;
}

function remove(id) {
  const task = taskRepo.delete(id);
  if (!task) throw new NotFoundError('任务不存在');
  return task;
}

function getSummary(projectId) {
  return taskRepo.getSummary(projectId);
}

module.exports = { list, getById, create, update, remove, getSummary };