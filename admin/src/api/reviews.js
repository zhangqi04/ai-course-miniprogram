import request from './request'

export function listReviews() {
  return request.get('/admin/reviews')
}

export function addReview(data) {
  return request.post('/admin/reviews', data)
}

export function updateReview(id, data) {
  return request.put(`/admin/reviews/${id}`, data)
}

export function deleteReview(id) {
  return request.delete(`/admin/reviews/${id}`)
}
