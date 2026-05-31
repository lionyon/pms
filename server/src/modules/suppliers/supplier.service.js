const supplierRepo = require('./supplier.repository');
const { NotFoundError, ConflictError } = require('../../utils/errors');

function list(options) {
  return supplierRepo.findAll(options);
}

function getById(id) {
  const supplier = supplierRepo.findById(id);
  if (!supplier) throw new NotFoundError('供应商不存在');
  return supplier;
}

function create(data) {
  const existing = supplierRepo.findByCode(data.code);
  if (existing) throw new ConflictError('供应商编码已存在');
  return supplierRepo.create(data);
}

function update(id, data) {
  const existing = supplierRepo.findById(id);
  if (!existing) throw new NotFoundError('供应商不存在');

  if (data.code && data.code !== existing.code) {
    const codeExists = supplierRepo.findByCode(data.code);
    if (codeExists) throw new ConflictError('供应商编码已存在');
  }

  const supplier = supplierRepo.update(id, data);
  if (!supplier) throw new NotFoundError('供应商不存在');
  return supplier;
}

function remove(id) {
  const supplier = supplierRepo.delete(id);
  if (!supplier) throw new NotFoundError('供应商不存在');
  return supplier;
}

function linkProject(projectId, supplierId, role) {
  const supplier = supplierRepo.findById(supplierId);
  if (!supplier) throw new NotFoundError('供应商不存在');

  return supplierRepo.linkProject(projectId, supplierId, role);
}

function unlinkProject(projectId, supplierId) {
  const result = supplierRepo.unlinkProject(projectId, supplierId);
  if (!result) throw new NotFoundError('关联关系不存在');
  return result;
}

function getLinkedProjects(supplierId) {
  const supplier = supplierRepo.findById(supplierId);
  if (!supplier) throw new NotFoundError('供应商不存在');
  return supplierRepo.getLinkedProjects(supplierId);
}

module.exports = { list, getById, create, update, remove, linkProject, unlinkProject, getLinkedProjects };