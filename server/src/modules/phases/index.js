const { Router } = require('express');
const ctrl = require('./phase.controller');
const { authenticate } = require('../../middleware/auth');
const { validate } = require('../../middleware/validate');
const { phaseSchema, updatePhaseSchema } = require('./phase.schema');

const router = Router();
router.use(authenticate);

router.get('/project/:projectId', ctrl.list);
router.get('/:id', ctrl.get);
router.post('/', validate(phaseSchema), ctrl.create);
router.post('/init/:projectId', ctrl.init);
router.put('/:id', validate(updatePhaseSchema), ctrl.update);
router.delete('/:id', ctrl.delete);

module.exports = router;