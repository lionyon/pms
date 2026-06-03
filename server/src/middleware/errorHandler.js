const logger = require('../utils/logger');
const { AppError } = require('../utils/errors');

function errorHandler(err, req, res, next) {
  if (res.headersSent) return next(err);

  if (err instanceof AppError) {
    logger.warn(`${err.code}: ${err.message}`, { path: req.path, method: req.method });
    return res.status(err.statusCode).json({
      success: false,
      code: err.statusCode,
      error: err.code,
      message: err.message,
    });
  }

  logger.error('Unhandled error', { error: err.message, stack: err.stack, path: req.path, method: req.method });

  const statusCode = err.status || err.statusCode || 500;
  return res.status(statusCode).json({
    success: false,
    code: statusCode,
    error: 'INTERNAL_ERROR',
    message: process.env.NODE_ENV === 'production' ? '服务器内部错误' : err.message,
  });
}

function notFoundHandler(req, res, next) {
  next(new AppError(`接口 ${req.method} ${req.path} 不存在`, 404, 'NOT_FOUND'));
}

module.exports = { errorHandler, notFoundHandler };