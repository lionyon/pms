const { Router } = require('express');
const { authenticate } = require('../../middleware/auth');
const { validate } = require('../../middleware/validate');
const { auditLog } = require('../../middleware/audit');
const { createMilestoneSchema, updateMilestoneSchema } = require('./milestone.schema');
const controller = require('./milestone.controller');

const router = Router();

router.use(authenticate);

router.get('/project/:projectId', controller.list);
router.get('/:id', controller.getById);
router.post('/', validate(createMilestoneSchema), auditLog('create', 'milestone'), controller.create);
router.put('/:id', validate(updateMilestoneSchema), auditLog('update', 'milestone'), controller.update);
router.delete('/:id', auditLog('delete', 'milestone'), controller.remove);

module.exports = router;