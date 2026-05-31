const issueRepo = require('./issue.repository');
const { NotFoundError } = require('../../utils/errors');

function list(projectId, options) {
  return issueRepo.findByProject(projectId, options);
}

function getById(id) {
  const issue = issueRepo.findById(id);
  if (!issue) throw new NotFoundError('问题不存在');
  return issue;
}

function create(data) {
  return issueRepo.create(data);
}

function update(id, data) {
  const issue = issueRepo.update(id, data);
  if (!issue) throw new NotFoundError('问题不存在');
  return issue;
}

function remove(id) {
  const issue = issueRepo.delete(id);
  if (!issue) throw new NotFoundError('问题不存在');
  return issue;
}

module.exports = { list, getById, create, update, remove };