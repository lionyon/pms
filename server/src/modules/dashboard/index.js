const { Router } = require('express');
const { authenticate } = require('../../middleware/auth');
const controller = require('./dashboard.controller');

const router = Router();

router.use(authenticate);

router.get('/', controller.getStats);

module.exports = router;