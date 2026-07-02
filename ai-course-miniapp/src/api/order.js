/**
 * 订单 API
 */
import { get, post } from './request'

/**
 * 获取课程配置
 */
export function getCourseConfig() {
	return get('/api/course/config')
}

/**
 * 获取课程大纲
 */
export function getSyllabus() {
	return get('/api/course/syllabus')
}

/**
 * 创建购买跳转记录
 */
export function createOrder(data) {
	return post('/api/order/create', data)
}

/**
 * 获取学员反馈
 */
export function getReviews() {
	return get('/api/reviews')
}

/**
 * 获取二维码列表
 */
export function getQRCodes() {
	return get('/api/qrcodes')
}

/**
 * 获取我的订单列表（分页）
 * @param {number} page - 页码
 * @param {number} size - 每页条数
 */
export function getMyOrders(page = 1, size = 10) {
	return get('/api/orders/my', { page, size })
}
