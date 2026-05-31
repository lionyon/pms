const express = require('express');
const cors = require('cors');
const helmet = require('helmet');
const compression = require('compression');
const morgan = require('morgan');
const rateLimit = require('express-rate-limit');
const config = require('./config');
const logger = require('./utils/logger');

require('./database');

const { errorHandler, notFoundHandler } = require('./middleware/errorHandler');

const authRouter = require('./modules/auth');
const usersRouter = require('./modules/users');
const projectsRouter = require('./modules/projects');
const phasesRouter = require('./modules/phases');
const tasksRouter = require('./modules/tasks');
const milestonesRouter = require('./modules/milestones');
const suppliersRouter = require('./modules/suppliers');
const documentsRouter = require('./modules/documents');
const qualityRouter = require('./modules/quality');
const issuesRouter = require('./modules/issues');
const dashboardRouter = require('./modules/dashboard');
const auditRouter = require('./modules/audit');

const app = express();

app.use(helmet());
app.use(cors({ origin: config.cors.origin, credentials: true }));
app.use(compression());
app.use(express.json({ limit: '10mb' }));
app.use(express.urlencoded({ extended: true }));
app.use(morgan('short', { stream: { write: msg => logger.info(msg.trim()) } }));

const limiter = rateLimit({
  windowMs: config.rateLimit.windowMs,
  max: config.rateLimit.max,
  standardHeaders: true,
  legacyHeaders: false,
  message: { success: false, code: 429, error: 'RATE_LIMIT', message: '请求过于频繁，请稍后再试' },
});
app.use('/api/', limiter);

app.get('/api/health', (req, res) => {
  res.json({ success: true, code: 200, data: { status: 'healthy', version: '2.0.0', uptime: process.uptime(), timestamp: new Date().toISOString() } });
});

app.use('/api/auth', authRouter);
app.use('/api/users', usersRouter);
app.use('/api/projects', projectsRouter);
app.use('/api/phases', phasesRouter);
app.use('/api/tasks', tasksRouter);
app.use('/api/milestones', milestonesRouter);
app.use('/api/suppliers', suppliersRouter);
app.use('/api/documents', documentsRouter);
app.use('/api/quality', qualityRouter);
app.use('/api/issues', issuesRouter);
app.use('/api/dashboard', dashboardRouter);
app.use('/api/audit', auditRouter);

app.use(notFoundHandler);
app.use(errorHandler);

const server = app.listen(config.port, () => {
  logger.info(`Server started on port ${config.port} in ${config.nodeEnv} mode`);
});

process.on('unhandledRejection', (reason) => {
  logger.error('Unhandled Rejection', { error: reason });
});

process.on('SIGTERM', () => {
  logger.info('SIGTERM received, shutting down...');
  server.close(() => process.exit(0));
});

module.exports = app;