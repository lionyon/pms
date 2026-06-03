class AppError extends Error {
  constructor(message, statusCode = 500, code = 'INTERNAL_ERROR') {
    super(message);
    this.statusCode = statusCode;
    this.code = code;
    this.isOperational = true;
    Error.captureStackTrace(this, this.constructor);
  }
}

class NotFoundError extends AppError {
  constructor(message = '资源不存在') { super(message, 404, 'NOT_FOUND'); }
}

class ValidationError extends AppError {
  constructor(message = '请求参数校验失败') { super(message, 400, 'VALIDATION_ERROR'); }
}

class UnauthorizedError extends AppError {
  constructor(message = '未授权访问') { super(message, 401, 'UNAUTHORIZED'); }
}

class ForbiddenError extends AppError {
  constructor(message = '权限不足') { super(message, 403, 'FORBIDDEN'); }
}

class ConflictError extends AppError {
  constructor(message = '数据冲突') { super(message, 409, 'CONFLICT'); }
}

module.exports = { AppError, NotFoundError, ValidationError, UnauthorizedError, ForbiddenError, ConflictError };