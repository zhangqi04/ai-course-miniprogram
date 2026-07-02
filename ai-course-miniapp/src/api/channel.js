/**
 * 来源渠道 API（获取可选的渠道列表）
 */
import { get } from './request'

export function getActiveChannels() {
  return get('/api/channels')
}
