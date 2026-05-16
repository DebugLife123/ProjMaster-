import request from '@/utils/request'

export function getRequirements(params) {
  return request.get('/requirements', { params })
}

export function getRequirement(id) {
  return request.get(`/requirements/${id}`)
}

export function createRequirement(data) {
  return request.post('/requirements', data)
}

export function updateRequirement(id, data) {
  return request.put(`/requirements/${id}`, data)
}

export function deleteRequirement(id) {
  return request.delete(`/requirements/${id}`)
}

export function reviewRequirement(id, result, comment) {
  return request.put(`/requirements/${id}/review`, null, { params: { result, comment } })
}

export function getRequirementChanges(id) {
  return request.get(`/requirements/${id}/changes`)
}

export function getRequirementStats(projectId) {
  return request.get(`/requirements/stats/${projectId}`)
}
