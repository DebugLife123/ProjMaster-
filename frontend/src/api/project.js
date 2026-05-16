import request from '@/utils/request'

export function getProjects(params) {
  return request.get('/projects', { params })
}

export function getProject(id) {
  return request.get(`/projects/${id}`)
}

export function getMyProjects() {
  return request.get('/projects/my')
}

export function createProject(data) {
  return request.post('/projects', data)
}

export function updateProject(id, data) {
  return request.put(`/projects/${id}`, data)
}

export function deleteProject(id) {
  return request.delete(`/projects/${id}`)
}

export function archiveProject(id) {
  return request.put(`/projects/${id}/archive`)
}

export function getMembers(projectId) {
  return request.get(`/projects/${projectId}/members`)
}

export function getProjectMemberUsers(projectId) {
  return request.get(`/projects/${projectId}/member-users`)
}

export function addMember(data) {
  return request.post('/projects/members', data)
}

export function removeMember(id) {
  return request.delete(`/projects/members/${id}`)
}

export function getMilestones(projectId) {
  return request.get(`/projects/${projectId}/milestones`)
}

export function addMilestone(data) {
  return request.post('/projects/milestones', data)
}

export function updateMilestone(id, data) {
  return request.put(`/projects/milestones/${id}`, data)
}

export function deleteMilestone(id) {
  return request.delete(`/projects/milestones/${id}`)
}
