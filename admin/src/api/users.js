import request from './request'
import axios from 'axios'

export function listUsers(params) {
  return request.get('/admin/users', { params })
}

export function updateUserStatus(id, status) {
  return request.put(`/admin/users/${id}/status`, { status })
}

export function exportUsers(params) {
  const token = localStorage.getItem('admin_token')
  return axios.get('/api/admin/users/export', {
    params,
    responseType: 'blob',
    headers: { Authorization: `Bearer ${token}` }
  }).then(res => {
    const url = URL.createObjectURL(res.data)
    const a = document.createElement('a')
    a.href = url
    a.download = '用户列表.xlsx'
    a.click()
    URL.revokeObjectURL(url)
  })
}

export function listLeads(params) {
  return request.get('/admin/leads', { params })
}

export function updateLeadFollow(id, data) {
  return request.put(`/admin/leads/${id}/follow`, data)
}

export function exportLeads(params) {
  const token = localStorage.getItem('admin_token')
  return axios.get('/api/admin/leads/export', {
    params,
    responseType: 'blob',
    headers: { Authorization: `Bearer ${token}` }
  }).then(res => {
    const url = URL.createObjectURL(res.data)
    const a = document.createElement('a')
    a.href = url
    a.download = '线索列表.xlsx'
    a.click()
    URL.revokeObjectURL(url)
  })
}

export function listActions(params) {
  return request.get('/admin/actions', { params })
}
