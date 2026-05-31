const { Router } = require('express');
const { authenticate } = require('../../middleware/auth');
const { validate } = require('../../middleware/validate');
const { auditLog } = require('../../middleware/audit');
const { createSupplierSchema, updateSupplierSchema, linkProjectSchema } = require('./supplier.schema');
const controller = require('./supplier.controller');

const router = Router();

router.use(authenticate);

router.get('/', controller.list);
router.get('/:id', controller.getById);
router.get('/:id/projects', controller.linkedProjects);
router.post('/', validate(createSupplierSchema), auditLog('create', 'supplier'), controller.create);
router.put('/:id', validate(updateSupplierSchema), auditLog('update', 'supplier'), controller.update);
router.delete('/:id', auditLog('delete', 'supplier'), controller.remove);
router.post('/link', validate(linkProjectSchema), auditLog('link', 'supplier'), controller.link);
router.delete('/link/:projectId/:supplierId', auditLog('unlink', 'supplier'), controller.unlink);

module.exports = router;