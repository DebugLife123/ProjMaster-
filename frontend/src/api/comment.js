import request from '@/utils/request'

export function getComments(entityType, entityId) {
  return request.get(`/comments/${entityType}/${entityId}`)
}

export function addComment(data) {
  return request.post('/comments', data)
}

export function deleteComment(id) {
  return request.delete(`/comments/${id}`)
}
