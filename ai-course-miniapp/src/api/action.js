/**
 * 用户行为上报 API
 */
import { post } from './request'

/**
 * 记录用户行为（埋点）
 */
export function reportAction(data) {
	return post('/api/actions', data)
}

/**
 * 便捷埋点方法
 */
export function track(actionType, options = {}) {
	return reportAction({
		actionType,
		actionValue: options.value || '',
		page: options.page || getCurrentPage(),
		channel: uni.getStorageSync('channel') || '',
		extraData: options.extra || {}
	})
}

/**
 * 获取当前页面路径
 */
function getCurrentPage() {
	const pages = getCurrentPages()
	if (pages.length > 0) {
		return '/' + pages[pages.length - 1].route
	}
	return ''
}
