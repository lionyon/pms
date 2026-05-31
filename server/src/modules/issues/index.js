const { Router } = require('express');
const { authenticate } = require('../../middleware/auth');
const { validate } = require('../../middleware/validate');
const { auditLog } = require('../../middleware/audit');
const { createIssueSchema, updateIssueSchema } = require('./issue.schema');
const controller = require('./issue.controller');

const router = Router();

router.use(authenticate);

router.get('/project/:projectId', controller.list);
router.get('/:id', controller.getById);
router.post('/', validate(createIssueSchema), auditLog('create', 'issue'), controller.create);
router.put('/:id', validate(updateIssueSchema), auditLog('update', 'issue'), controller.update);
router.delete('/:id', auditLog('delete', 'issue'), controller.remove);

module.exports = router;