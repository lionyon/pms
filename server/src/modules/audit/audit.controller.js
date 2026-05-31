const ApiResponse = require('../../utils/response');
const { getAuditLogs } = require('../../middleware/audit');

function list(req, res, next) {
  try {
    const options = {
      resource: req.query.resource,
      resourceId: req.query.resourceId,
      userId: req.query.userId,
      action: req.query.action,
      page: parseInt(req.query.page, 10) || 1,
      pageSize: parseInt(req.query.pageSize, 10) || 20,
    };
    const { rows, total } = getAuditLogs(options);
    res.json(ApiResponse.paginated(rows, total, options.page, options.pageSize));
  } catch (err) {
    next(err);
  }
}

module.exports = { list };