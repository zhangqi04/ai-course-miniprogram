/**
 * 优惠券 API
 */
import { get, post } from './request'

/**
 * 获取可用优惠券列表
 */
export function getCoupons() {
	return get('/api/coupons')
}

/**
 * 领取优惠券
 */
export function claimCoupon(couponId) {
	return post('/api/coupons/claim', { couponId })
}

/**
 * 获取我的优惠券
 */
export function getMyCoupons(status = 'all') {
	return get('/api/coupons/my', { status })
}
