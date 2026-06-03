const db = require('../database');
const { v4: uuidv4 } = require('uuid');
const logger = require('../utils/logger');

function auditLog(action, resource) {
  return (req, res, next) => {
    const originalJson = res.json.bind(res);
    res.json = function (body) {
      try {
        const details = {
          method: req.method,
          path: req.originalUrl,
          params: req.params,
          query: req.query,
          statusCode: res.statusCode,
        };
        db.prepare(
          'INSERT INTO audit_logs (id, user_id, username, action, resource, resource_id, details, ip_address) VALUES (?, ?, ?, ?, ?, ?, ?, ?)'
        ).run(
          uuidv4(),
          req.user?.id || null,
          req.user?.username || 'anonymous',
          action,
          resource,
          req.params.id || '',
          JSON.stringify(details),
          req.ip || ''
        );
      } catch (e) {
        logger.error('Audit log failed', { error: e.message });
      }
      return originalJson(body);
    };
    next();
  };
}

function getAuditLogs({ resource, resourceId, userId, action, page = 1, pageSize = 20 } = {}) {
  let sql = 'SELECT * FROM audit_logs WHERE 1=1';
  const params = [];
  if (resource) { sql += ' AND resource = ?'; params.push(resource); }
  if (resourceId) { sql += ' AND resource_id = ?'; params.push(resourceId); }
  if (userId) { sql += ' AND user_id = ?'; params.push(userId); }
  if (action) { sql += ' AND action = ?'; params.push(action); }

  const countSql = sql.replace('SELECT *', 'SELECT COUNT(*) as total');
  const total = db.prepare(countSql).get(...params).total;

  sql += ' ORDER BY created_at DESC LIMIT ? OFFSET ?';
  params.push(pageSize, (page - 1) * pageSize);
  const rows = db.prepare(sql).all(...params);
  return { rows, total };
}

module.exports = { auditLog, getAuditLogs };