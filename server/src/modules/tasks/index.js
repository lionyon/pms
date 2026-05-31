const { Router } = require('express');
const { authenticate } = require('../../middleware/auth');
const { validate } = require('../../middleware/validate');
const { auditLog } = require('../../middleware/audit');
const { createTaskSchema, updateTaskSchema } = require('./task.schema');
const controller = require('./task.controller');

const router = Router();

router.use(authenticate);

router.get('/project/:projectId', controller.list);
router.get('/project/:projectId/summary', controller.getSummary);
router.get('/:id', controller.getById);
router.post('/', validate(createTaskSchema), auditLog('create', 'task'), controller.create);
router.put('/:id', validate(updateTaskSchema), auditLog('update', 'task'), controller.update);
router.delete('/:id', auditLog('delete', 'task'), controller.remove);

module.exports = router;