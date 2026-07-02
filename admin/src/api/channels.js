import request from './request'

export function listChannels() {
  return request.get('/admin/channels')
}

export function addChannel(data) {
  return request.post('/admin/channels', data)
}

export function updateChannel(id, data) {
  return request.put(`/admin/channels/${id}`, data)
}

export function deleteChannel(id) {
  return request.delete(`/admin/channels/${id}`)
}
