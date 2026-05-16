import request from '@/utils/request'

export function getTasks(params) {
  return request.get('/tasks', { params })
}

export function getTask(id) {
  return request.get(`/tasks/${id}`)
}

export function getProjectTasks(projectId) {
  return request.get(`/tasks/project/${projectId}`)
}

export function createTask(data) {
  return request.post('/tasks', data)
}

export function updateTask(id, data) {
  return request.put(`/tasks/${id}`, data)
}

export function deleteTask(id) {
  return request.delete(`/tasks/${id}`)
}

export function updateProgress(id, progress) {
  return request.put(`/tasks/${id}/progress`, null, { params: { progress } })
}

export function getOverdueTasks(projectId) {
  return request.get(`/tasks/overdue/${projectId}`)
}

export function getTaskStats(projectId) {
  return request.get(`/tasks/stats/${projectId}`)
}

export function getChildTasks(parentId) {
  return request.get(`/tasks/${parentId}/children`)
}
