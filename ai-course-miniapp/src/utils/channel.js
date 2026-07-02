/**
 * 渠道参数工具
 */

/**
 * 获取当前渠道来源
 */
export function getChannel() {
	return uni.getStorageSync('channel') || ''
}

/**
 * 设置渠道来源（从启动参数或分享参数解析）
 */
export function setChannel(channel) {
	if (channel) {
		uni.setStorageSync('channel', channel)
	}
}

/**
 * 从 options 中解析渠道参数
 * 用于页面 onLoad 时调用
 */
export function parseChannelFromOptions(options) {
	if (options?.channel) {
		setChannel(options.channel)
		return options.channel
	}
	return getChannel()
}

/**
 * 渠道显示名称映射
 */
export const CHANNEL_MAP = {
	'bilibili': 'B站',
	'xiaohongshu': '小红书',
	'pengyouquan': '朋友圈',
	'shequn': '社群',
	'shipinhao': '视频号',
	'other': '其他渠道'
}

/**
 * 获取渠道显示名
 */
export function getChannelName(channel) {
	return CHANNEL_MAP[channel] || channel || '未知'
}
