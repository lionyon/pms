const db = require('../../database');
const userRepo = require('./user.repository');
const { NotFoundError, ForbiddenError, ConflictError } = require('../../utils/errors');

function list(options) {
  return userRepo.findAll(options);
}

function getById(id) {
  const user = userRepo.findById(id);
  if (!user) throw new NotFoundError('用户不存在');
  return user;
}

function update(id, data) {
  const user = userRepo.update(id, data);
  if (!user) throw new NotFoundError('用户不存在');
  return user;
}

function updateStatus(id, status, currentUserId) {
  if (id === currentUserId && status === 'disabled') {
    throw new ForbiddenError('不能禁用自己的账户');
  }

  const user = userRepo.findById(id);
  if (!user) throw new NotFoundError('用户不存在');

  if (user.role === 'admin' && status === 'disabled') {
    const adminCount = db.prepare(
      "SELECT COUNT(*) as count FROM users WHERE role = 'admin' AND status = 'active'"
    ).get();
    if (adminCount.count <= 1) {
      throw new ConflictError('不能禁用最后一个活跃管理员');
    }
  }

  return userRepo.updateStatus(id, status);
}

module.exports = { list, getById, update, updateStatus };