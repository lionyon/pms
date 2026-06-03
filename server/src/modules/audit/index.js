const { Router } = require('express');
const { authenticate, authorize } = require('../../middleware/auth');
const controller = require('./audit.controller');

const router = Router();

router.use(authenticate);
router.use(authorize('admin', 'manager'));

router.get('/', controller.list);

module.exports = router;