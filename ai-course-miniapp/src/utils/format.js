/**
 * 格式化工具
 */

/**
 * 格式化价格（保留两位小数）
 */
export function formatPrice(price) {
	if (price === null || price === undefined) return '0.00'
	return Number(price).toFixed(2)
}

/**
 * 格式化时长（秒 → 分:秒 或 时:分:秒）
 */
export function formatDuration(seconds) {
	if (!seconds || seconds <= 0) return '00:00'
	const h = Math.floor(seconds / 3600)
	const m = Math.floor((seconds % 3600) / 60)
	const s = seconds % 60
	if (h > 0) {
		return `${pad(h)}:${pad(m)}:${pad(s)}`
	}
	return `${pad(m)}:${pad(s)}`
}

function pad(n) {
	return n < 10 ? '0' + n : '' + n
}

/**
 * 格式化日期时间
 */
export function formatDate(dateStr, format = 'YYYY-MM-DD HH:mm:ss') {
	if (!dateStr) return ''
	const date = new Date(dateStr.replace(/-/g, '/'))
	const map = {
		'YYYY': date.getFullYear(),
		'MM': pad(date.getMonth() + 1),
		'DD': pad(date.getDate()),
		'HH': pad(date.getHours()),
		'mm': pad(date.getMinutes()),
		'ss': pad(date.getSeconds())
	}
	let result = format
	Object.entries(map).forEach(([key, val]) => {
		result = result.replace(key, val)
	})
	return result
}

/**
 * 格式化剩余时间（倒计时用）
 */
export function formatCountdown(seconds) {
	if (seconds <= 0) return '已结束'
	const d = Math.floor(seconds / 86400)
	const h = Math.floor((seconds % 86400) / 3600)
	const m = Math.floor((seconds % 3600) / 60)
	const s = seconds % 60
	if (d > 0) {
		return `${d}天${h}小时${m}分`
	}
	if (h > 0) {
		return `${h}小时${m}分${s}秒`
	}
	return `${m}分${s}秒`
}

/**
 * 电话号码脱敏
 */
export function maskPhone(phone) {
	if (!phone || phone.length < 7) return phone || ''
	return phone.slice(0, 3) + '****' + phone.slice(-4)
}

/**
 * 微信号脱敏
 */
export function maskWechat(wechatId) {
	if (!wechatId) return ''
	if (wechatId.length <= 3) return wechatId.slice(0, 1) + '***'
	return wechatId.slice(0, 2) + '***' + wechatId.slice(-2)
}

/**
 * 唤起小程序客服
 * 优先使用微信内置客服会话（需在微信公众平台后台绑定客服账号）；
 * 微信小程序建议在模板层用 <button open-type="contact"> 替代此函数。
 */
export function openCustomerService() {
	uni.showActionSheet({
		itemList: ['联系在线客服', '拨打咨询电话'],
		success: (res) => {
			if (res.tapIndex === 0) {
				// #ifdef MP-WEIXIN
				// 调用微信内置客服会话（需在公众平台后台配置客服账号）
				wx.openCustomerServiceChat({
					extInfo: { url: '' }, // 可在此填写客服页面链接
					corpId: '',           // 企业微信 corpId（如使用企业微信客服则填写）
					fail: () => {
						uni.showToast({ title: '客服暂不可用，请拨打咨询电话', icon: 'none' })
					}
				})
				// #endif
				// #ifndef MP-WEIXIN
				uni.showToast({ title: '请拨打咨询电话联系客服', icon: 'none' })
				// #endif
			} else if (res.tapIndex === 1) {
				uni.makePhoneCall({
					phoneNumber: '400-000-0000'
				})
			}
		}
	})
}
