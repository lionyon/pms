const { Router } = require('express');
const { authenticate, authorize } = require('../../middleware/auth');
const { validate } = require('../../middleware/validate');
const { auditLog } = require('../../middleware/audit');
const { updateUserSchema } = require('./user.schema');
const controller = require('./user.controller');

const router = Router();

router.use(authenticate);

router.get('/profile', controller.profile);
router.get('/', authorize('admin'), controller.list);
router.get('/:id', authorize('admin'), controller.getById);
router.put('/:id', authorize('admin'), validate(updateUserSchema), auditLog('update', 'user'), controller.update);
router.patch('/:id/status', authorize('admin'), auditLog('update_status', 'user'), controller.updateStatus);

module.exports = router;