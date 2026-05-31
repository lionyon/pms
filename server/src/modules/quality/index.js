const { Router } = require('express');
const { authenticate } = require('../../middleware/auth');
const { validate } = require('../../middleware/validate');
const { auditLog } = require('../../middleware/audit');
const { createQualitySchema, updateQualitySchema } = require('./quality.schema');
const controller = require('./quality.controller');

const router = Router();

router.use(authenticate);

router.get('/project/:projectId', controller.list);
router.get('/:id', controller.getById);
router.post('/', validate(createQualitySchema), auditLog('create', 'quality_check'), controller.create);
router.put('/:id', validate(updateQualitySchema), auditLog('update', 'quality_check'), controller.update);
router.delete('/:id', auditLog('delete', 'quality_check'), controller.remove);

module.exports = router;