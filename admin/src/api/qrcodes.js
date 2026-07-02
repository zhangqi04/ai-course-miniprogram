import request from './request'

export function listQrcodes() {
  return request.get('/admin/qrcodes')
}

export function addQrcode(data) {
  return request.post('/admin/qrcodes', data)
}

export function updateQrcode(id, data) {
  return request.put(`/admin/qrcodes/${id}`, data)
}

export function deleteQrcode(id) {
  return request.delete(`/admin/qrcodes/${id}`)
}
