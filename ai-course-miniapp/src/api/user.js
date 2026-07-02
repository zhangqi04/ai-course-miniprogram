/**
 * 用户 API
 */
import { get, post, put } from './request'

/**
 * 微信登录
 */
export function login(data) {
	return post('/api/user/login', data)
}

/**
 * 获取用户信息
 */
export function getUserInfo() {
	return get('/api/user/info')
}

/**
 * 更新用户信息
 */
export function updateUserInfo(data) {
	return put('/api/user/info', data)
}
