import request from './request'

export function listCoupons(params) {
  return request.get('/admin/coupons', { params })
}

export function addCoupon(data) {
  return request.post('/admin/coupons', data)
}

export function updateCoupon(id, data) {
  return request.put(`/admin/coupons/${id}`, data)
}

export function disableCoupon(id) {
  return request.put(`/admin/coupons/${id}/disable`)
}

export function resetCouponClaims() {
  return request.put('/admin/coupons/reset-claims')
}
