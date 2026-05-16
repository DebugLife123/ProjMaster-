import request from '@/utils/request'

export function getMessages(params) {
  return request.get('/messages', { params })
}

export function getUnreadCount() {
  return request.get('/messages/unread-count')
}

export function markAsRead(id) {
  return request.put(`/messages/${id}/read`)
}

export function markAllAsRead() {
  return request.put('/messages/read-all')
}

export function sendMessage(data) {
  return request.post('/messages/send', data)
}

// 协作/聊天
export function getConversations() {
  return request.get('/messages/conversations')
}

export function getConversationMessages(peerId, params) {
  return request.get(`/messages/conversations/${peerId}`, { params })
}

export function sendChatMessage(data) {
  return request.post('/messages/chat', data)
}

export function deleteChatMessage(id) {
  return request.delete(`/messages/chat/${id}`)
}
