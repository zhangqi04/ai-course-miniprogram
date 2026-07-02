/**
 * 联系 / 线索提交 API
 * 调用 POST /api/contacts 将留资存入 lead_contact 表
 */
import { post } from './request'
import { track } from './action'

/**
 * 提交用户联系方式（留资）
 * 同时写入 lead_contact 表和行为埋点
 * @param {Object} data - { phone, wechatId, learningGoal?, remark?, page? }
 */
export function submitContact(data) {
	const page = data.page || getCurrentPagePath()
	const channel = uni.getStorageSync('channel') || ''

	// 写入 lead_contact 表（专用留资接口）
	const leadPromise = post('/api/contacts', {
		phone: data.phone || '',
		wechatId: data.wechatId || '',
		learningGoal: data.learningGoal || '',
		remark: data.remark || '',
		page,
		channel
	})

	// 同时上报埋点（保留原有行为数据）
	track('submit_contact', {
		value: data.phone || '',
		page,
		extra: {
			wechatId: data.wechatId || '',
			learningGoal: data.learningGoal || ''
		}
	})

	return leadPromise
}

function getCurrentPagePath() {
	const pages = getCurrentPages()
	if (pages.length > 0) {
		return '/' + pages[pages.length - 1].route
	}
	return ''
}
