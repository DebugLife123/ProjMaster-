import request from '@/utils/request'

export function getStats() {
  return request.get('/dashboard/stats')
}

export function getProjectTrend() {
  return request.get('/dashboard/project-trend')
}

export function getDefectTrend(days) {
  return request.get('/dashboard/defect-trend', { params: { days } })
}
