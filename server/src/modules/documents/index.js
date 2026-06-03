const { Router } = require('express');
const { authenticate } = require('../../middleware/auth');
const { validate } = require('../../middleware/validate');
const { auditLog } = require('../../middleware/audit');
const { createDocumentSchema, updateDocumentSchema } = require('./document.schema');
const controller = require('./document.controller');

const router = Router();

router.use(authenticate);

router.get('/project/:projectId', controller.list);
router.get('/:id', controller.getById);
router.post('/', validate(createDocumentSchema), auditLog('create', 'document'), controller.create);
router.put('/:id', validate(updateDocumentSchema), auditLog('update', 'document'), controller.update);
router.delete('/:id', auditLog('delete', 'document'), controller.remove);

module.exports = router;