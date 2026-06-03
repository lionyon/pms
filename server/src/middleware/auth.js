const jwt = require('jsonwebtoken');
const config = require('../config');
const { UnauthorizedError, ForbiddenError } = require('../utils/errors');
const db = require('../database');

function authenticate(req, res, next) {
  const authHeader = req.headers.authorization;
  if (!authHeader || !authHeader.startsWith('Bearer ')) {
    return next(new UnauthorizedError('缺少认证令牌'));
  }

  const token = authHeader.split(' ')[1];
  try {
    const decoded = jwt.verify(token, config.jwt.secret);
    const user = db.prepare('SELECT id, username, display_name, email, role, department, status FROM users WHERE id = ?').get(decoded.userId);
    if (!user) return next(new UnauthorizedError('用户不存在'));
    if (user.status !== 'active') return next(new ForbiddenError('账户已被禁用'));
    req.user = user;
    next();
  } catch (err) {
    if (err.name === 'TokenExpiredError') return next(new UnauthorizedError('令牌已过期，请重新登录'));
    return next(new UnauthorizedError('无效的认证令牌'));
  }
}

function optionalAuth(req, res, next) {
  const authHeader = req.headers.authorization;
  if (!authHeader || !authHeader.startsWith('Bearer ')) return next();

  const token = authHeader.split(' ')[1];
  try {
    const decoded = jwt.verify(token, config.jwt.secret);
    const user = db.prepare('SELECT id, username, display_name, email, role, department, status FROM users WHERE id = ?').get(decoded.userId);
    if (user && user.status === 'active') req.user = user;
  } catch (err) {}
  next();
}

const ROLES_HIERARCHY = { admin: 100, manager: 80, engineer: 50, viewer: 20 };

function authorize(...allowedRoles) {
  return (req, res, next) => {
    if (!req.user) return next(new UnauthorizedError('请先登录'));
    if (allowedRoles.length === 0) return next();
    const userLevel = ROLES_HIERARCHY[req.user.role] || 0;
    const hasPermission = allowedRoles.some(role => userLevel >= (ROLES_HIERARCHY[role] || 0));
    if (!hasPermission) return next(new ForbiddenError('权限不足，无法执行此操作'));
    next();
  };
}

function generateToken(userId) {
  return jwt.sign({ userId }, config.jwt.secret, { expiresIn: config.jwt.expiresIn });
}

function generateRefreshToken() {
  const { v4: uuidv4 } = require('uuid');
  return uuidv4();
}

module.exports = { authenticate, optionalAuth, authorize, generateToken, generateRefreshToken };