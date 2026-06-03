const { Router } = require('express');
const ctrl = require('./auth.controller');
const { authenticate } = require('../../middleware/auth');
const { validate } = require('../../middleware/validate');
const { loginSchema, registerSchema, refreshTokenSchema, changePasswordSchema } = require('./auth.schema');

const router = Router();

router.post('/login', validate(loginSchema), ctrl.login);
router.post('/register', validate(registerSchema), ctrl.register);
router.post('/refresh', validate(refreshTokenSchema), ctrl.refreshToken);
router.post('/logout', authenticate, ctrl.logout);
router.put('/change-password', authenticate, validate(changePasswordSchema), ctrl.changePassword);
router.get('/profile', authenticate, ctrl.profile);

module.exports = router;