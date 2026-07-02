import request from './request'

// 课程配置
export function getCourseConfig() {
  return request.get('/admin/course-config')
}

export function updateCourseConfig(id, data) {
  return request.put(`/admin/course-config/${id}`, data)
}

// 落地页配置
export function getLandingConfig() {
  return request.get('/admin/landing')
}

export function updateLandingConfig(id, data) {
  return request.put(`/admin/landing/${id}`, data)
}

// 章节管理
export function listChapters(params) {
  return request.get('/admin/chapters', { params })
}

export function addChapter(data) {
  return request.post('/admin/chapters', data)
}

export function updateChapter(id, data) {
  return request.put(`/admin/chapters/${id}`, data)
}

export function deleteChapter(id) {
  return request.delete(`/admin/chapters/${id}`)
}

// 试听课管理
export function listTrialLessons(params) {
  return request.get('/admin/trial-lessons', { params })
}

export function addTrialLesson(data) {
  return request.post('/admin/trial-lessons', data)
}

export function updateTrialLesson(id, data) {
  return request.put(`/admin/trial-lessons/${id}`, data)
}

export function deleteTrialLesson(id) {
  return request.delete(`/admin/trial-lessons/${id}`)
}
