import request from '@/utils/request'

export function uploadFile(formData) {
  return request.post('/files/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function deleteFile(id) {
  return request.delete(`/files/${id}`)
}

export function getFiles(entityType, entityId) {
  return request.get('/files/list', { params: { entityType, entityId } })
}

// 协作共享文件
export function getSharedFiles() {
  return request.get('/files/shared')
}

export function uploadSharedFile(formData) {
  return request.post('/files/shared/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function getDownloadUrl(id) {
  return `/api/files/download/${id}`
}
