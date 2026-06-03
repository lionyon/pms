const ApiResponse = require('../../utils/response');
const dashboardRepo = require('./dashboard.repository');

function getStats(req, res, next) {
  try {
    const stats = dashboardRepo.getStats();
    res.json(ApiResponse.success(stats));
  } catch (err) {
    next(err);
  }
}

module.exports = { getStats };