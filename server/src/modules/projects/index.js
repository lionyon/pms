const { Router } = require('express');
const ctrl = require('./project.controller');
const { authenticate } = require('../../middleware/auth');
const { validate } = require('../../middleware/validate');
const { auditLog } = require('../../middleware/audit');
const { createProjectSchema, updateProjectSchema, querySchema } = require('./project.schema');

const router = Router();

router.use(authenticate);

router.get('/', validate(querySchema, 'query'), ctrl.list);
router.get('/:id', ctrl.getById);
router.get('/:id/detail', ctrl.getDetailed);
router.get('/:id/stats', ctrl.getStats);
router.post('/', validate(createProjectSchema), auditLog('create', 'project'), ctrl.create);
router.put('/:id', validate(updateProjectSchema), auditLog('update', 'project'), ctrl.update);
router.delete('/:id', auditLog('delete', 'project'), ctrl.delete);

module.exports = router;