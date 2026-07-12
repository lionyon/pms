import request from '../request'

export function getDashboardOverview() {
  return request({ url: '/report/dashboard/overview', method: 'get' })
}

export function getMilestone() {
  return request({ url: '/report/dashboard/milestone', method: 'get' })
}

export function getProgress() {
  return request({ url: '/report/dashboard/progress', method: 'get' })
}

export function getMoldStatus() {
  return request({ url: '/report/dashboard/mold-status', method: 'get' })
}

export function getQualityStats() {
  return request({ url: '/report/dashboard/quality', method: 'get' })
}

export function getCostSummary() {
  return request({ url: '/report/dashboard/cost', method: 'get' })
}

export function getMyTasks(userId: number) {
  return request({ url: '/report/dashboard/my-tasks', method: 'get', params: { userId } })
}

export function getProjectTrend() {
  return request({ url: '/report/dashboard/trend', method: 'get' })
}
