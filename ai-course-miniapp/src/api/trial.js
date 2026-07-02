/**
 * 试听课 API
 */
import { get, post } from './request'

/**
 * 获取试听课列表
 */
export function getTrialLessons(page = 1, size = 20) {
	return get('/api/trial-lessons', { page, size })
}

/**
 * 获取试听课详情
 */
export function getTrialLessonDetail(id) {
	return get(`/api/trial-lessons/${id}`)
}

/**
 * 获取我的试听记录列表（需要登录）
 * 用于个人中心显示试听次数和完成数
 */
export function getMyTrialRecords() {
	return get('/api/trial-records/my')
}

/**
 * 保存/更新试听记录（进度上报）
 * @param {Object} data - { lessonId, action, watchDuration, watchPercentage }
 *   action: 'reserve' | 'watching' | 'completed'
 */
export function saveTrialRecord(data) {
	return post('/api/trial-records', data)
}
