<template>
	<view class="buy-page">
		<Loading v-if="loading" text="加载订单信息..." />

		<template v-else>
			<!-- 课程概要 -->
			<view class="course-summary">
				<view class="summary-icon">
					<text class="icon-emoji">📚</text>
				</view>
				<view class="summary-info">
					<text class="summary-name">{{ courseInfo?.courseName || 'AI实战训练营' }}</text>
					<text class="summary-desc" v-if="courseInfo?.courseDesc">{{ courseInfo.courseDesc }}</text>
				</view>
			</view>

			<!-- 选择优惠券 -->
			<view class="section">
				<text class="section-title">选择优惠券</text>
				<view
					class="coupon-select-item"
					v-for="coupon in myCoupons"
					:key="coupon.claimId || coupon.id"
					:class="{ selected: selectedCouponId === (coupon.claimId || coupon.id) }"
					@tap="selectCoupon(coupon)"
				>
					<view class="coupon-select-left">
						<text class="coupon-value">
							{{ coupon.type === 'fixed' ? '¥' + coupon.value : (coupon.value * 100) + '%' }}
						</text>
						<text class="coupon-name">{{ coupon.name }}</text>
					</view>
					<view class="coupon-select-right">
						<view class="radio-circle" :class="{ checked: selectedCouponId === (coupon.claimId || coupon.id) }">
							<view class="radio-dot" v-if="selectedCouponId === (coupon.claimId || coupon.id)"></view>
						</view>
					</view>
				</view>
				<view class="no-coupon" v-if="myCoupons.length === 0">
					<text>暂无可用优惠券</text>
					<text class="go-coupon" @tap="goToCoupon">去领取 ›</text>
				</view>
			</view>

			<!-- 价格明细 -->
			<view class="section">
				<text class="section-title">价格明细</text>
				<view class="price-row">
					<text class="price-label">课程价格</text>
					<text class="price-value">¥{{ formatPrice(courseInfo?.price || 2999) }}</text>
				</view>
				<view class="price-row" v-if="discountAmount > 0">
					<text class="price-label price-discount-label">优惠减免</text>
					<text class="price-value price-discount">-¥{{ formatPrice(discountAmount) }}</text>
				</view>
				<view class="price-row price-total">
					<text class="price-label">合计</text>
					<text class="price-value price-total-value">¥{{ formatPrice(finalPrice) }}</text>
				</view>
			</view>

			<!-- 联系方式（手机号必填） -->
			<view class="section">
				<text class="section-title">联系方式 <text class="required-mark">*</text><text style="font-size:22rpx;color:#999;font-weight:400;"> 手机号必填</text></text>
				<input class="contact-input required" v-model="phone" placeholder="* 请输入手机号" maxlength="11" />
				<input class="contact-input" v-model="wechatId" placeholder="微信号（选填）" />
				<text class="section-title" style="margin-top:24rpx;">你是从哪里了解到我们的？</text>
				<view class="channel-select">
					<view
						class="channel-tag"
						v-for="ch in channelOptions"
						:key="ch.id"
						:class="{ active: selectedChannel === ch.code }"
						@tap="selectedChannel = selectedChannel === ch.code ? '' : ch.code"
					>
						<text>{{ ch.name }}</text>
					</view>
				</view>
			</view>

			<!-- 底部操作 -->
			<view class="buy-action">
				<button class="buy-btn" @tap="handleBuy" :disabled="submitting">
					<text v-if="!submitting">立即报名 ¥{{ formatPrice(finalPrice) }}</text>
					<text v-else>提交中...</text>
				</button>
				<text class="buy-tip">点击报名即表示同意《课程服务协议》</text>
			</view>

			<view class="bottom-safe"></view>
		</template>
	</view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getCourseConfig, createOrder } from '@/api/order'
import { getMyCoupons } from '@/api/coupon'
import { submitContact } from '@/api/contact'
import { track } from '@/api/action'
import { getActiveChannels } from '@/api/channel'
import { formatPrice } from '@/utils/format'
import Loading from '@/components/Loading.vue'

const loading = ref(true)
const submitting = ref(false)
const courseInfo = ref(null)
const myCoupons = ref([])
const selectedCouponId = ref(null)
const selectedCoupon = ref(null)
const phone = ref('')
const wechatId = ref('')
const channelOptions = ref([])
const selectedChannel = ref('')

const discountAmount = computed(() => {
	if (!selectedCoupon.value) return 0
	const c = selectedCoupon.value
	if (c.type === 'fixed') return c.value
	if (c.type === 'percent') {
		const basePrice = courseInfo.value?.price || 0
		const discount = basePrice * (1 - c.value)
		return Math.min(discount, c.maxAmount || discount)
	}
	return 0
})

const finalPrice = computed(() => {
	const base = courseInfo.value?.price || 2999
	return Math.max(0, base - discountAmount.value)
})

onMounted(async () => {
	try {
		const [channels, config, coupons] = await Promise.all([
			getActiveChannels().catch(() => []),
			getCourseConfig().catch(() => null),
			getMyCoupons('unused').catch(() => [])
		])
		channelOptions.value = Array.isArray(channels) ? channels : []
		courseInfo.value = config
		myCoupons.value = Array.isArray(coupons) ? coupons : []
	} catch (e) {
		console.error('加载订单页失败:', e)
	} finally {
		loading.value = false
	}
})

function selectCoupon(coupon) {
	const id = coupon.claimId || coupon.id
	if (selectedCouponId.value === id) {
		selectedCouponId.value = null
		selectedCoupon.value = null
	} else {
		selectedCouponId.value = id
		selectedCoupon.value = coupon
	}
}

async function handleBuy() {
	if (submitting.value) return

	// 手机号必填校验
	if (!phone.value || !/^1\d{10}$/.test(phone.value)) {
		uni.showToast({ title: '请填写正确的手机号', icon: 'none' })
		return
	}

	submitting.value = true

	try {
		const res = await createOrder({
			couponId: selectedCoupon.value?.id || null,
			channel: selectedChannel.value || uni.getStorageSync('channel') || '',
			remark: `phone:${phone.value || ''}, wechat:${wechatId.value || ''}, channel:${selectedChannel.value || ''}`
		})

		// 上报 submit_contact
		if (phone.value || wechatId.value) {
			track('submit_contact', {
				value: phone.value || '',
				page: '/pages/buy/index',
				extra: { wechatId: wechatId.value || '', channel: selectedChannel.value || '' }
			})
			submitContact({
				phone: phone.value || '',
				wechatId: wechatId.value || '',
				page: '/pages/buy/index',
				channel: selectedChannel.value || ''
			}).catch(() => {})
		}

		track('click_signup', { page: '/pages/buy/index', extra: { action: 'confirm_buy', orderNo: res.orderNo } })
		track('click_buy', {
			extra: {
				orderNo: res.orderNo,
				hasCoupon: !!selectedCoupon.value,
				finalPrice: finalPrice.value
			}
		})

		// 跳转小鹅通购买链接
		if (res.targetUrl) {
			// #ifdef MP-WEIXIN
			// 微信小程序无法直接跳转外部 URL，使用 web-view 中转页承载
			uni.setStorageSync('pendingBuyUrl', res.targetUrl)
			uni.navigateTo({ url: '/pages/buy/webview' })
			// #endif

			// #ifndef MP-WEIXIN
			// H5 / 其他平台：复制链接并提示
			uni.setClipboardData({
				data: res.targetUrl,
				success: () => {
					uni.showModal({
						title: '购买链接已复制',
						content: '请粘贴到浏览器打开完成购买',
						confirmText: '知道了'
					})
				}
			})
			// #endif
		}
	} catch (e) {
		uni.showToast({ title: e.message || '提交失败', icon: 'none' })
	} finally {
		submitting.value = false
	}
}

function goToCoupon() {
	uni.switchTab({ url: '/pages/coupon/claim' })
}
</script>

<style lang="scss" scoped>
.buy-page {
	min-height: 100vh;
	background: #f5f6fa;
	padding-bottom: 160rpx;
}

.course-summary {
	background: #fff;
	padding: 32rpx;
	display: flex;
	gap: 24rpx;
	align-items: center;
	border-bottom: 1rpx solid #f5f5f5;
}

.summary-icon {
	width: 80rpx;
	height: 80rpx;
	background: linear-gradient(135deg, #e8f4fd, #f0e6ff);
	border-radius: 20rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
}

.icon-emoji {
	font-size: 40rpx;
}

.summary-info {
	flex: 1;
}

.summary-name {
	font-size: 30rpx;
	font-weight: 600;
	color: #1a1a2e;
	display: block;
	margin-bottom: 4rpx;
}

.summary-desc {
	font-size: 22rpx;
	color: #999;
	display: block;
}

.section {
	background: #fff;
	padding: 32rpx;
	margin-bottom: 16rpx;
}

.section-title {
	font-size: 28rpx;
	font-weight: 600;
	color: #1a1a2e;
	display: block;
	margin-bottom: 20rpx;
}

.coupon-select-item {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 20rpx;
	border: 2rpx solid #eee;
	border-radius: 16rpx;
	margin-bottom: 12rpx;
	transition: all 0.2s;

	&.selected {
		border-color: #f5222d;
		background: #fff5f5;
	}
}

.coupon-select-left {
	display: flex;
	flex-direction: column;
	gap: 4rpx;
}

.coupon-value {
	font-size: 28rpx;
	font-weight: 700;
	color: #f5222d;
}

.coupon-name {
	font-size: 22rpx;
	color: #666;
}

.radio-circle {
	width: 36rpx;
	height: 36rpx;
	border-radius: 50%;
	border: 2rpx solid #ddd;
	display: flex;
	align-items: center;
	justify-content: center;

	&.checked {
		border-color: #f5222d;

		.radio-dot {
			width: 20rpx;
			height: 20rpx;
			background: #f5222d;
			border-radius: 50%;
		}
	}
}

.no-coupon {
	display: flex;
	justify-content: space-between;
	align-items: center;
	font-size: 24rpx;
	color: #999;
	padding: 16rpx 0;
}

.go-coupon {
	color: #4A90D9;
	font-weight: 500;
}

.price-row {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 12rpx 0;
}

.price-label {
	font-size: 26rpx;
	color: #666;
}

.price-value {
	font-size: 26rpx;
	font-weight: 600;
	color: #1a1a2e;
}

.price-discount-label {
	color: #52c41a;
}

.price-discount {
	color: #52c41a;
}

.price-total {
	border-top: 2rpx solid #f5f5f5;
	margin-top: 8rpx;
	padding-top: 20rpx;
}

.price-total-value {
	font-size: 36rpx;
	font-weight: 800;
	color: #f5222d;
}

.required-mark {
	color: #f5222d;
	font-size: 28rpx;
}

.contact-input {
	width: 100%;
	height: 72rpx;
	border: 1px solid #eee;
	border-radius: 12rpx;
	padding: 0 20rpx;
	font-size: 26rpx;
	margin-bottom: 16rpx;
	box-sizing: border-box;
}

.contact-input.required {
	border-color: #ff4d4f;
	background: #fff8f8;
}

.contact-input.required:focus {
	border-color: #f5222d;
}

.channel-select {
	display: flex;
	flex-wrap: wrap;
	gap: 12rpx;
	margin-top: 8rpx;
}

.channel-tag {
	padding: 14rpx 28rpx;
	border: 2rpx solid #e0e0e0;
	border-radius: 36rpx;
	font-size: 24rpx;
	color: #666;
	background: #fafafa;
}

.channel-tag.active {
	border-color: #4A90D9;
	background: #e8f0fe;
	color: #4A90D9;
}

.buy-action {
	position: fixed;
	bottom: 0;
	left: 0;
	right: 0;
	padding: 24rpx 32rpx;
	padding-bottom: env(safe-area-inset-bottom, 20rpx);
	background: #fff;
	box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.08);
}

.buy-btn {
	width: 100%;
	height: 88rpx;
	background: linear-gradient(135deg, #f5222d, #ff4d4f);
	color: #fff;
	font-size: 32rpx;
	font-weight: 600;
	border-radius: 44rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	box-shadow: 0 8rpx 24rpx rgba(245, 34, 45, 0.3);

	&:disabled {
		opacity: 0.7;
	}
}

.buy-tip {
	font-size: 20rpx;
	color: #bbb;
	text-align: center;
	display: block;
	margin-top: 12rpx;
}

.bottom-safe {
	height: 40rpx;
}
</style>
