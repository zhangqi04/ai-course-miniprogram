<template>
	<view class="coupon-page">
		<!-- 加载 -->
		<Loading v-if="loading" text="加载优惠..." />

		<template v-else>
			<!-- 顶部优惠氛围 -->
			<view class="coupon-hero">
				<text class="hero-emoji">🎉</text>
				<text class="hero-title">限时优惠</text>
				<text class="hero-desc">领取专属优惠券，立即开启AI学习之旅</text>
				<!-- 倒计时 -->
				<view class="hero-countdown" v-if="latestCouponEndTime">
					<text class="countdown-label">优惠倒计时</text>
					<CountdownTimer
						:targetTime="latestCouponEndTime"
						:showDays="true"
						@end="onCountdownEnd"
						:customStyle="{ color: '#fff' }"
					/>
				</view>
			</view>

			<!-- 早鸟价专区 -->
			<view class="early-bird-section">
				<view class="early-bird-header">
					<text class="early-bird-icon">🐦</text>
					<text class="early-bird-title">早鸟特惠</text>
					<text class="early-bird-badge">限时</text>
				</view>
				<view class="early-bird-body">
					<view class="early-bird-price-row">
						<text class="early-bird-label">早鸟价</text>
						<text class="early-bird-price">¥1999</text>
						<text class="early-bird-original">原价¥4999</text>
					</view>
					<view class="early-bird-save">
						<text class="early-bird-save-text">立即报名立省 ¥3000</text>
					</view>
				</view>
			</view>

			<!-- 赠品说明 -->
			<view class="gift-section">
				<text class="gift-title">🎁 报名赠品</text>
				<view class="gift-list">
					<view class="gift-item">
						<text class="gift-icon">📚</text>
						<text class="gift-name">AI学习资料包</text>
						<text class="gift-desc">含课程讲义、代码合集、推荐书单</text>
					</view>
					<view class="gift-item">
						<text class="gift-icon">💻</text>
						<text class="gift-name">1对1职业规划</text>
						<text class="gift-desc">资深导师为你定制AI学习路径</text>
					</view>
					<view class="gift-item">
						<text class="gift-icon">👥</text>
						<text class="gift-name">终身学习社群</text>
						<text class="gift-desc">与2000+校友共同成长，资源持续更新</text>
					</view>
					<view class="gift-item">
						<text class="gift-icon">🎯</text>
						<text class="gift-name">简历面试辅导</text>
						<text class="gift-desc">结业后提供简历修改与模拟面试</text>
					</view>
				</view>
			</view>

			<!-- 可用优惠券列表 -->
			<view class="coupon-list">
				<text class="list-title">可领取优惠</text>

				<view
					class="coupon-card fade-in"
					v-for="(item, idx) in availableCoupons"
					:key="item.id"
					:style="{ animationDelay: idx * 0.1 + 's' }"
				>
					<view class="coupon-left" :class="item.type">
						<text class="coupon-value">
							<text class="coupon-symbol" v-if="item.type === 'fixed'">¥</text>
							{{ item.type === 'fixed' ? item.value : (item.value * 100) + '%' }}
						</text>
						<text class="coupon-label" v-if="item.type === 'percent'">OFF</text>
						<text class="coupon-name">{{ item.name }}</text>
					</view>
					<view class="coupon-divider">
						<view class="divider-dot top"></view>
						<view class="divider-line"></view>
						<view class="divider-dot bottom"></view>
					</view>
					<view class="coupon-right">
						<text class="coupon-desc" v-if="item.description">{{ item.description }}</text>
						<text class="coupon-remain" v-if="item.remainCount !== undefined">
							剩余 {{ item.remainCount }} 张
						</text>
						<text class="coupon-time">至 {{ formatDate(item.endTime, 'MM/DD') }}</text>
						<button
							class="coupon-btn"
							:class="{ claimed: item.claimed, expired: isExpired(item) }"
							:disabled="item.claimed || isExpired(item)"
							@tap="handleClaim(item)"
						>
							{{ item.claimed ? '已领取' : isExpired(item) ? '已过期' : '立即领取' }}
						</button>
					</view>
				</view>

				<!-- 空状态 -->
				<view class="empty-state" v-if="availableCoupons.length === 0 && !loading">
					<text class="empty-icon">🎫</text>
					<text>暂无可用优惠券</text>
				</view>
			</view>

			<!-- 立即报名按钮 -->
			<view class="buy-now-section">
				<button class="buy-now-btn" @tap="goToBuy">立即报名 · 早鸟价¥1999</button>
				<text class="buy-now-tip">限时优惠，名额有限，先到先得</text>
			</view>

			<!-- 我的优惠券 -->
			<view class="my-coupons-section" v-if="myCoupons.length > 0">
				<text class="list-title">我的优惠券</text>
				<view
					class="my-coupon-card"
					v-for="item in myCoupons"
					:key="item.claimId"
					:class="getCouponStatusClass(item)"
				>
					<view class="my-coupon-left">
						<text class="my-coupon-value">
							{{ item.type === 'fixed' ? '¥' + item.value : (item.value * 100) + '%' }}
						</text>
						<text class="my-coupon-name">{{ item.name }}</text>
					</view>
					<view class="my-coupon-right">
						<text class="my-coupon-status">{{ getCouponStatusText(item) }}</text>
						<text class="my-coupon-time" v-if="item.endTime">至 {{ formatDate(item.endTime, 'MM/DD') }}</text>
					</view>
				</view>
			</view>

			<!-- 底部提示 -->
			<view class="coupon-footer">
				<text class="footer-tip">* 优惠券不可叠加使用，每笔订单限用一张</text>
			</view>
		</template>

		<!-- 优惠领取成功弹窗 -->
		<CouponPopup
			:visible="showClaimPopup"
			:coupon="claimedCoupon"
			type="coupon"
			:showContact="true"
			title="🎉 领取成功！"
			subtitle="优惠券已发放到您的账户"
			@close="showClaimPopup = false"
			@contact="onContactSubmit"
		/>
	</view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getCoupons, claimCoupon, getMyCoupons } from '@/api/coupon'
import { submitContact } from '@/api/contact'
import { track } from '@/api/action'
import { formatDate } from '@/utils/format'
import Loading from '@/components/Loading.vue'
import CountdownTimer from '@/components/CountdownTimer.vue'
import CouponPopup from '@/components/CouponPopup.vue'

const loading = ref(true)
const availableCoupons = ref([])
const myCoupons = ref([])
const showClaimPopup = ref(false)
const claimedCoupon = ref(null)

// 最新优惠券的结束时间（用于倒计时）
const latestCouponEndTime = computed(() => {
	if (availableCoupons.value.length === 0) return ''
	const latest = availableCoupons.value.reduce((a, b) => {
		return a.endTime > b.endTime ? a : b
	})
	return latest.endTime || ''
})

onMounted(async () => {
	await loadCoupons()
})

async function loadCoupons() {
	try {
		loading.value = true
		const [coupons, my] = await Promise.all([
			getCoupons().catch(() => []),
			getMyCoupons().catch(() => [])
		])
		availableCoupons.value = Array.isArray(coupons) ? coupons : []
		myCoupons.value = Array.isArray(my) ? my : []
	} catch (e) {
		console.error('加载优惠券失败:', e)
		uni.showToast({ title: '加载失败', icon: 'none' })
	} finally {
		loading.value = false
	}
}

function isExpired(coupon) {
	if (!coupon.endTime) return false
	return new Date(coupon.endTime.replace(/-/g, '/')).getTime() < Date.now()
}

async function handleClaim(coupon) {
	if (coupon.claimed || isExpired(coupon)) return

	try {
		track('click_coupon', {
			value: String(coupon.id),
			page: '/pages/coupon/claim'
		})

		const res = await claimCoupon(coupon.id)

		// 更新本地状态
		coupon.claimed = true

		// 记录领取事件
		track('claim_coupon', {
			value: String(coupon.id),
			extra: { couponName: coupon.name }
		})

		// 显示领取成功弹窗
		claimedCoupon.value = coupon
		showClaimPopup.value = true

		// 刷新我的优惠券
		try {
			myCoupons.value = await getMyCoupons()
		} catch (_) {}
	} catch (e) {
		uni.showToast({ title: e.message || '领取失败', icon: 'none' })
	}
}

function getCouponStatusClass(item) {
	if (item.useStatus === 1) return 'used'
	if (item.useStatus === 2 || isExpired(item)) return 'expired'
	return 'unused'
}

function getCouponStatusText(item) {
	if (item.useStatus === 1) return '已使用'
	if (item.useStatus === 2 || isExpired(item)) return '已过期'
	return '未使用'
}

function onCountdownEnd() {
	console.log('优惠倒计时结束')
}

function onContactSubmit(data) {
	track('submit_contact', {
		value: data.phone || '',
		page: '/pages/coupon/claim',
		extra: { wechatId: data.wechatId || '' }
	})
	submitContact({
		phone: data.phone || '',
		wechatId: data.wechatId || '',
		page: '/pages/coupon/claim'
	}).catch(() => {})
}

function goToBuy() {
	track('click_buy', { page: '/pages/coupon/claim' })
	uni.navigateTo({ url: '/pages/buy/index' })
}

// 重新加载（tab 切换时）
onMounted(() => {
	// #ifdef MP-WEIXIN
	uni.showShareMenu({
		withShareTicket: true,
		menus: ['shareAppMessage', 'shareTimeline']
	})
	// #endif
})
</script>

<style lang="scss" scoped>
.coupon-page {
	min-height: 100vh;
	background: #f5f6fa;
	padding-bottom: 40rpx;
}

/* === Hero === */
.coupon-hero {
	background: linear-gradient(135deg, #f5222d, #ff4d4f, #fa8c16);
	padding: 48rpx 32rpx 64rpx;
	text-align: center;
	position: relative;
	overflow: hidden;

	&::before {
		content: '';
		position: absolute;
		top: -100rpx;
		right: -100rpx;
		width: 400rpx;
		height: 400rpx;
		background: radial-gradient(circle, rgba(255,255,255,0.1) 0%, transparent 70%);
		border-radius: 50%;
	}
}

.hero-emoji {
	font-size: 64rpx;
	display: block;
	margin-bottom: 16rpx;
}

.hero-title {
	font-size: 44rpx;
	font-weight: 800;
	color: #fff;
	display: block;
	margin-bottom: 12rpx;
}

.hero-desc {
	font-size: 26rpx;
	color: rgba(255, 255, 255, 0.85);
	display: block;
	margin-bottom: 24rpx;
}

.hero-countdown {
	display: flex;
	align-items: center;
	justify-content: center;
	gap: 12rpx;
}

.countdown-label {
	font-size: 24rpx;
	color: rgba(255, 255, 255, 0.7);
}

/* === 早鸟价 === */
.early-bird-section {
	margin: -32rpx 32rpx 24rpx;
	background: #fff;
	border-radius: 20rpx;
	overflow: hidden;
	box-shadow: 0 4rpx 20rpx rgba(245, 34, 45, 0.1);
	position: relative;
	z-index: 2;
}

.early-bird-header {
	background: linear-gradient(135deg, #f5222d, #ff4d4f);
	padding: 20rpx 24rpx;
	display: flex;
	align-items: center;
	gap: 12rpx;
}

.early-bird-icon {
	font-size: 28rpx;
}

.early-bird-title {
	font-size: 28rpx;
	font-weight: 700;
	color: #fff;
	flex: 1;
}

.early-bird-badge {
	padding: 4rpx 16rpx;
	background: rgba(255,255,255,0.25);
	color: #fff;
	font-size: 20rpx;
	border-radius: 20rpx;
}

.early-bird-body {
	padding: 24rpx;
}

.early-bird-price-row {
	display: flex;
	align-items: baseline;
	gap: 12rpx;
	margin-bottom: 12rpx;
}

.early-bird-label {
	font-size: 24rpx;
	color: #666;
}

.early-bird-price {
	font-size: 48rpx;
	font-weight: 800;
	color: #f5222d;
}

.early-bird-original {
	font-size: 24rpx;
	color: #bbb;
	text-decoration: line-through;
}

.early-bird-save {
	background: #fff1f0;
	padding: 12rpx 20rpx;
	border-radius: 12rpx;
}

.early-bird-save-text {
	font-size: 24rpx;
	color: #f5222d;
	font-weight: 500;
}

/* === 赠品 === */
.gift-section {
	margin: 0 32rpx 24rpx;
	background: #fff;
	border-radius: 20rpx;
	padding: 24rpx;
	box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.04);
}

.gift-title {
	font-size: 28rpx;
	font-weight: 700;
	color: #1a1a2e;
	display: block;
	margin-bottom: 20rpx;
}

.gift-list {
	display: grid;
	grid-template-columns: 1fr 1fr;
	gap: 16rpx;
}

.gift-item {
	background: #f5f6fa;
	border-radius: 12rpx;
	padding: 20rpx 16rpx;
	display: flex;
	flex-direction: column;
	gap: 6rpx;
}

.gift-icon {
	font-size: 28rpx;
}

.gift-name {
	font-size: 24rpx;
	font-weight: 600;
	color: #1a1a2e;
}

.gift-desc {
	font-size: 20rpx;
	color: #999;
	line-height: 1.4;
}

/* === 优惠券列表 === */
.coupon-list {
	padding: 0 32rpx;
	margin-bottom: 24rpx;
}

.list-title {
	font-size: 32rpx;
	font-weight: 700;
	color: #1a1a2e;
	display: block;
	padding: 0 0 24rpx;
}

.coupon-card {
	background: #fff;
	border-radius: 20rpx;
	display: flex;
	margin-bottom: 20rpx;
	overflow: hidden;
	box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.06);
	animation: fadeIn 0.3s ease-out backwards;

	&:active {
		transform: scale(0.98);
	}
}

.coupon-left {
	width: 200rpx;
	padding: 28rpx 16rpx;
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	position: relative;

	&.fixed {
		background: linear-gradient(135deg, #f5222d, #ff4d4f);
	}

	&.percent {
		background: linear-gradient(135deg, #fa8c16, #f5222d);
	}
}

.coupon-value {
	font-size: 48rpx;
	font-weight: 800;
	color: #fff;
	display: flex;
	align-items: baseline;
}

.coupon-symbol {
	font-size: 28rpx;
}

.coupon-label {
	font-size: 20rpx;
	color: rgba(255, 255, 255, 0.8);
	font-weight: 600;
}

.coupon-name {
	font-size: 22rpx;
	color: rgba(255, 255, 255, 0.9);
	margin-top: 8rpx;
}

.coupon-divider {
	width: 20rpx;
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	background: #fff;
	position: relative;
}

.divider-dot {
	width: 12rpx;
	height: 12rpx;
	background: #f5f6fa;
	border-radius: 50%;
	position: absolute;

	&.top { top: -6rpx; }
	&.bottom { bottom: -6rpx; }
}

.divider-line {
	width: 2rpx;
	height: 100%;
	background: repeating-linear-gradient(
		to bottom,
		#e0e0e0 0,
		#e0e0e0 8rpx,
		transparent 8rpx,
		transparent 16rpx
	);
}

.coupon-right {
	flex: 1;
	padding: 24rpx 24rpx 24rpx 16rpx;
	display: flex;
	flex-direction: column;
	justify-content: center;
	gap: 8rpx;
}

.coupon-desc {
	font-size: 22rpx;
	color: #666;
	line-height: 1.4;
}

.coupon-remain {
	font-size: 20rpx;
	color: #fa8c16;
}

.coupon-time {
	font-size: 20rpx;
	color: #bbb;
}

.coupon-btn {
	height: 56rpx;
	background: linear-gradient(135deg, #f5222d, #ff4d4f);
	color: #fff;
	font-size: 24rpx;
	font-weight: 600;
	border-radius: 28rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	margin-top: 4rpx;
	width: 160rpx;
	align-self: flex-end;
	box-shadow: 0 4rpx 12rpx rgba(245, 34, 45, 0.25);

	&:active:not(.claimed):not(.expired) {
		opacity: 0.9;
		transform: scale(0.95);
	}

	&.claimed, &.expired {
		background: #e0e0e0;
		color: #999;
		box-shadow: none;
	}
}

/* === 立即报名 === */
.buy-now-section {
	padding: 0 32rpx 24rpx;
	text-align: center;
}

.buy-now-btn {
	width: 100%;
	height: 88rpx;
	background: linear-gradient(135deg, #f5222d, #ff4d4f);
	color: #fff;
	font-size: 32rpx;
	font-weight: 700;
	border-radius: 44rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	box-shadow: 0 8rpx 24rpx rgba(245, 34, 45, 0.3);
}

.buy-now-tip {
	font-size: 22rpx;
	color: #bbb;
	display: block;
	margin-top: 12rpx;
}

/* === 我的优惠券 === */
.my-coupons-section {
	padding: 0 32rpx;
}

.my-coupon-card {
	background: #fff;
	border-radius: 16rpx;
	padding: 24rpx;
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 16rpx;
	border: 2rpx solid transparent;

	&.used {
		opacity: 0.6;
	}
	&.expired {
		opacity: 0.5;
		border-color: #eee;
	}
}

.my-coupon-left {
	display: flex;
	flex-direction: column;
	gap: 4rpx;
}

.my-coupon-value {
	font-size: 32rpx;
	font-weight: 700;
	color: #f5222d;

	.my-coupon-card.expired &,
	.my-coupon-card.used & {
		color: #999;
	}
}

.my-coupon-name {
	font-size: 24rpx;
	color: #333;
}

.my-coupon-right {
	text-align: right;
}

.my-coupon-status {
	font-size: 24rpx;
	font-weight: 500;
	color: #52c41a;
	display: block;

	.my-coupon-card.used & { color: #999; }
	.my-coupon-card.expired & { color: #bbb; }
}

.my-coupon-time {
	font-size: 20rpx;
	color: #bbb;
	display: block;
	margin-top: 4rpx;
}

/* === 底部 === */
.coupon-footer {
	padding: 40rpx 32rpx;
	text-align: center;
}

.footer-tip {
	font-size: 22rpx;
	color: #ccc;
}

@keyframes fadeIn {
	from { opacity: 0; transform: translateY(20rpx); }
	to { opacity: 1; transform: translateY(0); }
}
</style>
