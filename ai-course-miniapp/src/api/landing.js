/**
 * 落地页 API
 */
import { get } from './request'

/**
 * 获取落地页配置
 */
export function getLanding() {
	return get('/api/landing')
}
