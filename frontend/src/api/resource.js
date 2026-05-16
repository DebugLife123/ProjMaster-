import request from '@/utils/request'

export function logWorkHour(data) {
  return request.post('/resources/work-hour', data)
}

export function getWorkHours(params) {
  return request.get('/resources/work-hours', { params })
}

export function getMonthlyReport(params) {
  return request.get('/resources/monthly-report', { params })
}

export function getMemberLoad(projectId) {
  return request.get(`/resources/member-load/${projectId}`)
}

export function setBudget(data) {
  return request.post('/resources/budget', data)
}

export function updateBudget(id, data) {
  return request.put(`/resources/budget/${id}`, data)
}

export function getBudgets(projectId) {
  return request.get(`/resources/budgets/${projectId}`)
}

export function getBudgetSummary(projectId) {
  return request.get(`/resources/budget-summary/${projectId}`)
}
