import request from './request'
import axios from 'axios'

export function listOrders(params) {
  return request.get('/admin/orders', { params })
}

export function exportOrders(params) {
  const token = localStorage.getItem('admin_token')
  return axios.get('/api/admin/orders/export', {
    params,
    responseType: 'blob',
    headers: { Authorization: `Bearer ${token}` }
  }).then(res => {
    const url = URL.createObjectURL(res.data)
    const a = document.createElement('a')
    a.href = url
    a.download = '订单列表.xlsx'
    a.click()
    URL.revokeObjectURL(url)
  })
}
