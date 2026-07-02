<template>
	<view class="landing-page">
		<!-- 加载状态 -->
		<Loading v-if="loading" text="加载中..." />

		<!-- 主内容 -->
		<scroll-view
			v-else
			class="page-scroll"
			scroll-y
			@scrolltolower="onScrollToLower"
			refresher-enabled
			:refresher-triggered="refreshing"
			@refresherrefresh="onRefresh"
		>
			<!-- === 顶部 Hero 区域 === -->
			<view class="hero-section">
				<image class="hero-bg" src="/static/hero-bg.png" mode="scaleToFill" v-if="false"></image>
				<view class="hero-content fade-in">
					<text class="hero-badge">🔥 限时优惠</text>
					<text class="hero-title">{{ landing.title || 'AI实战训练营' }}</text>
					<text class="hero-subtitle">{{ landing.subtitle || '零基础入门到项目实战，30天掌握AI核心技能' }}</text>

					<!-- 价格信息 -->
					<view class="hero-price" v-if="courseConfig">
						<text class="price-current">¥{{ formatPrice(courseConfig.price) }}</text>
						<text class="price-original">¥{{ formatPrice(courseConfig.originalPrice) }}</text>
						<text class="price-discount" v-if="courseConfig.originalPrice">
							省¥{{ formatPrice(courseConfig.originalPrice - courseConfig.price) }}
						</text>
					</view>

					<!-- 倒计时 -->
					<view class="hero-countdown" v-if="couponEndTime">
						<text class="countdown-label">优惠剩余</text>
						<CountdownTimer
							:targetTime="couponEndTime"
							:showDays="true"
							@end="onCountdownEnd"
						/>
					</view>

					<!-- 试听引导 -->
					<view class="trial-entrance" @tap="goToTrial">
						<text class="trial-icon">▶</text>
						<text class="trial-text">{{ landing.trialReminderText || '免费试听' }}</text>
					</view>

					<!-- 添加老师微信入口 -->
					<view class="wechat-entrance" @tap="showQRCode">
						<text class="wechat-icon">💬</text>
						<text class="wechat-text">添加老师微信</text>
					</view>
				</view>
			</view>

			<!-- === 核心卖点 === -->
			<view class="section sell-points-section">
				<text class="section-title">课程亮点</text>
				<view class="sell-points-grid">
					<view
						class="sell-point-card"
						v-for="(point, idx) in sellPoints"
						:key="idx"
						:style="{ animationDelay: idx * 0.1 + 's' }"
					>
						<view class="sell-point-icon">
							<text class="icon-text">{{ sellPointIcons[idx] || '✦' }}</text>
						</view>
						<text class="sell-point-text">{{ point }}</text>
					</view>
				</view>
			</view>

			<!-- === 适合人群 === -->
			<view class="section audience-section" v-if="audienceList.length > 0">
				<text class="section-title">适合人群</text>
				<view class="audience-tags">
					<text
						class="audience-tag"
						v-for="(item, idx) in audienceList"
						:key="idx"
					>{{ item }}</text>
				</view>
			</view>

			<!-- === 学习成果 === -->
			<view class="section outcome-section" v-if="outcomeList.length > 0">
				<text class="section-title">学习成果</text>
				<view class="outcome-list">
					<view
						class="outcome-item"
						v-for="(item, idx) in outcomeList"
						:key="idx"
					>
						<view class="outcome-check">
							<text class="check-icon">✓</text>
						</view>
						<text class="outcome-text">{{ item }}</text>
					</view>
				</view>
			</view>

			<!-- === 主讲老师 === -->
			<view class="section teacher-section" v-if="landing.teacherName">
				<text class="section-title">主讲老师</text>
				<view class="teacher-card">
					<image
						class="teacher-avatar"
						:src="landing.teacherAvatar || '/static/default-avatar.png'"
						mode="aspectFill"
					></image>
					<view class="teacher-info">
						<text class="teacher-name">{{ landing.teacherName }}</text>
						<text class="teacher-title" v-if="landing.teacherTitle">{{ landing.teacherTitle }}</text>
						<text class="teacher-desc" v-if="landing.teacherDesc">{{ landing.teacherDesc }}</text>
					</view>
				</view>
			</view>

			<!-- === 课程大纲预览 === -->
			<view class="section syllabus-section">
				<view class="section-header">
					<text class="section-title">课程大纲</text>
					<text class="section-more" @tap="goToSyllabus">查看全部 ›</text>
				</view>
				<view class="syllabus-preview">
					<view
						class="chapter-item"
						v-for="(chapter, idx) in syllabusPreview"
						:key="chapter.id"
					>
						<view class="chapter-num">{{ padChapter(idx + 1) }}</view>
						<view class="chapter-info">
							<text class="chapter-name">{{ chapter.chapterName }}</text>
							<text class="chapter-count">{{ chapter.lessonCount }}节课 · {{ chapter.duration || '' }}</text>
						</view>
					</view>
				</view>
			</view>

			<!-- === 学员反馈 === -->
			<view class="section review-section" v-if="reviews.length > 0">
				<view class="section-header">
					<text class="section-title">学员反馈</text>
					<text class="section-more" @tap="goToReviews">查看更多 ›</text>
				</view>
				<scroll-view class="review-scroll" scroll-x show-scrollbar="false">
					<view
						class="review-card"
						v-for="item in reviews"
						:key="item.id"
					>
						<view class="review-header">
							<image
								class="review-avatar"
								:src="item.avatar || '/static/default-avatar.png'"
								mode="aspectFill"
							></image>
							<view class="review-user">
								<text class="review-name">{{ item.studentName }}</text>
								<StarRating :rating="item.rating" :size="20" :disabled="true" />
							</view>
						</view>
						<text class="review-content">{{ item.content }}</text>
						<view class="review-tags" v-if="item.tags && item.tags.length > 0">
							<text class="review-tag" v-for="tag in item.tags" :key="tag">{{ tag }}</text>
						</view>
					</view>
				</scroll-view>
			</view>

			<!-- === 底部操作区 === -->
			<view class="bottom-action-section">
				<view class="action-card">
					<text class="action-title">立即开启AI学习之旅</text>
					<text class="action-desc">限时优惠，名额有限</text>
					<view class="action-buttons">
						<button class="btn-trial" @tap="goToTrial">免费试听</button>
						<button class="btn-buy" @tap="goToBuy">立即报名</button>
					</view>
				</view>
			</view>

			<!-- === 底部安全区域 === -->
			<view class="bottom-safe"></view>
		</scroll-view>

		<!-- === 悬浮底部按钮 === -->
		<view class="fixed-bottom-bar">
			<view class="bar-price" v-if="courseConfig">
				<text class="bar-price-current">¥{{ formatPrice(courseConfig.price) }}</text>
				<text class="bar-price-original">¥{{ formatPrice(courseConfig.originalPrice) }}</text>
			</view>
			<view class="bar-buttons">
				<button class="bar-btn bar-btn-trial" @tap="goToTrial">免费试听</button>
				<button class="bar-btn bar-btn-buy" @tap="goToBuy">立即报名</button>
			</view>
		</view>

		<!-- 优惠弹窗 -->
		<CouponPopup
			:visible="showCouponPopup"
			:coupon="popupCoupon"
			type="coupon"
			:showContact="true"
			title="🎉 恭喜获得专属优惠！"
			@close="showCouponPopup = false"
			@claim="onCouponClaimed"
			@contact="onContactSubmit"
		/>

		<!-- 老师微信二维码弹窗 -->
		<QrCodePopup
			:visible="showQrCode"
			@close="showQrCode = false"
		/>
	</view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getLanding } from '@/api/landing'
import { getCourseConfig, getSyllabus, getReviews } from '@/api/order'
import { getMyCoupons } from '@/api/coupon'
import { submitContact } from '@/api/contact'
import { track } from '@/api/action'
import { isLoggedIn } from '@/utils/auth'
import { formatPrice } from '@/utils/format'
import { parseChannelFromOptions } from '@/utils/channel'
import Loading from '@/components/Loading.vue'
import CountdownTimer from '@/components/CountdownTimer.vue'
import StarRating from '@/components/StarRating.vue'
import CouponPopup from '@/components/CouponPopup.vue'
import QrCodePopup from '@/components/QrCodePopup.vue'

// === 数据状态 ===
const loading = ref(true)
const refreshing = ref(false)
const landing = ref({})
const courseConfig = ref(null)
const syllabusList = ref([])
const reviews = ref([])
const showCouponPopup = ref(false)
const popupCoupon = ref(null)
const showQrCode = ref(false)

// === 计算属性 ===

// 卖点图标列表（emoji 装饰）
const sellPointIcons = ['🚀', '💼', '👨‍🏫', '📝', '🎓']

// 卖点列表
const sellPoints = computed(() => {
	return landing.value.sellPoints || []
})

// 适合人群
const audienceList = computed(() => {
	const text = landing.value.targetAudience || ''
	return text.split('\n').filter(item => item.trim())
})

// 学习成果
const outcomeList = computed(() => {
	return landing.value.learningOutcomes || []
})

// 课程大纲预览（取前3章）
const syllabusPreview = computed(() => {
	return syllabusList.value.slice(0, 3)
})

// 优惠结束时间（从优惠券接口获取）
const couponEndTime = computed(() => {
	return landing.value?.couponEndTime || ''
})

function padChapter(n) {
	return n < 10 ? '0' + n : '' + n
}

// === 生命周期 ===
onMounted(async () => {
	// 解析渠道参数
	const launchOptions = uni.getLaunchOptionsSync()
	parseChannelFromOptions(launchOptions.query)

	await loadData()

	// 首页访问埋点
	track('view_home', { page: '/pages/index/index' })

	// #ifdef MP-WEIXIN
	uni.showShareMenu({
		withShareTicket: true,
		menus: ['shareAppMessage', 'shareTimeline']
	})
	// #endif
})

// === 数据加载 ===
async function loadData() {
	try {
		loading.value = true
		const [landingData, configData, syllabusData, reviewData] = await Promise.all([
			getLanding().catch(() => ({})),
			getCourseConfig().catch(() => null),
			getSyllabus().catch(() => []),
			getReviews().catch(() => [])
		])
		landing.value = landingData || {}
		courseConfig.value = configData
		syllabusList.value = syllabusData || []
		reviews.value = reviewData || []

		// 已登录用户：获取优惠券倒计时
		if (isLoggedIn()) {
			const myCoupons = await getMyCoupons('unused').catch(() => [])
			if (Array.isArray(myCoupons) && myCoupons.length > 0) {
				const latest = myCoupons.reduce((a, b) => (a.endTime > b.endTime ? a : b))
				if (latest?.endTime) {
					landing.value.couponEndTime = latest.endTime
				}
			}
		}
	} catch (e) {
		console.error('加载首页数据失败:', e)
	} finally {
		loading.value = false
	}
}

async function onRefresh() {
	refreshing.value = true
	await loadData()
	refreshing.value = false
}

function onScrollToLower() {
	// 触底加载更多（暂无分页需求）
}

// === 页面跳转 ===
function showQRCode() {
	track('click_wechat', { page: '/pages/index/index' })
	track('click_group', { page: '/pages/index/index' })
	showQrCode.value = true
}

function goToTrial() {
	track('click_trial', { page: '/pages/index/index' })
	uni.switchTab({ url: '/pages/trial/list' })
}

function goToSyllabus() {
	track('click_syllabus', { page: '/pages/index/index' })
	uni.navigateTo({ url: '/pages/course/syllabus' })
}

function goToReviews() {
	uni.navigateTo({ url: '/pages/review/index' })
}

function goToBuy() {
	track('click_signup', { page: '/pages/index/index', extra: { action: 'go_buy' } })
	track('click_buy', { page: '/pages/index/index' })
	uni.navigateTo({ url: '/pages/buy/index' })
}

function goToCoupon() {
	track('click_signup', { page: '/pages/index/index', extra: { action: 'go_coupon' } })
	track('click_coupon', { page: '/pages/index/index' })
	uni.switchTab({ url: '/pages/coupon/claim' })
}

// === 事件处理 ===
function onCountdownEnd() {
	console.log('优惠倒计时结束')
}

function onCouponClaimed(res) {
	console.log('优惠券领取成功:', res)
}

function onContactSubmit(data) {
	console.log('用户留资:', data)
	submitContact({
		phone: data.phone || '',
		wechatId: data.wechatId || '',
		page: '/pages/index/index'
	}).catch(() => {})
}

</script>

<style lang="scss" scoped>
.landing-page {
	min-height: 100vh;
	background: #f5f6fa;
}

.page-scroll {
	height: 100vh;
	padding-bottom: 120rpx;
}

/* === Hero 区域 === */
.hero-section {
	background: linear-gradient(180deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
	padding: 60rpx 32rpx 80rpx;
	position: relative;
	overflow: hidden;

	&::before {
		content: '';
		position: absolute;
		top: -200rpx;
		right: -200rpx;
		width: 600rpx;
		height: 600rpx;
		background: radial-gradient(circle, rgba(74, 144, 217, 0.15) 0%, transparent 70%);
		border-radius: 50%;
	}

	&::after {
		content: '';
		position: absolute;
		bottom: -100rpx;
		left: -100rpx;
		width: 400rpx;
		height: 400rpx;
		background: radial-gradient(circle, rgba(255, 107, 107, 0.1) 0%, transparent 70%);
		border-radius: 50%;
	}
}

.hero-content {
	position: relative;
	z-index: 1;
	display: flex;
	flex-direction: column;
	align-items: center;
}

.hero-badge {
	display: inline-block;
	padding: 8rpx 24rpx;
	background: linear-gradient(135deg, #f5222d, #ff4d4f);
	color: #fff;
	font-size: 22rpx;
	border-radius: 24rpx;
	margin-bottom: 24rpx;
}

.hero-title {
	font-size: 48rpx;
	font-weight: 800;
	color: #fff;
	text-align: center;
	line-height: 1.3;
	margin-bottom: 16rpx;
}

.hero-subtitle {
	font-size: 26rpx;
	color: rgba(255, 255, 255, 0.8);
	text-align: center;
	line-height: 1.5;
	margin-bottom: 24rpx;
	max-width: 600rpx;
}

.hero-price {
	display: flex;
	align-items: baseline;
	gap: 12rpx;
	margin-bottom: 24rpx;
}

.price-current {
	font-size: 52rpx;
	font-weight: 800;
	color: #ff4d4f;
}

.price-original {
	font-size: 28rpx;
	color: rgba(255, 255, 255, 0.5);
	text-decoration: line-through;
}

.price-discount {
	font-size: 22rpx;
	padding: 4rpx 12rpx;
	background: rgba(255, 77, 79, 0.2);
	color: #ff4d4f;
	border-radius: 8rpx;
}

.hero-countdown {
	display: flex;
	align-items: center;
	gap: 12rpx;
	margin-bottom: 24rpx;
}

.countdown-label {
	font-size: 24rpx;
	color: rgba(255, 255, 255, 0.7);
}

.trial-entrance {
	display: flex;
	align-items: center;
	gap: 12rpx;
	padding: 16rpx 32rpx;
	border: 1px solid rgba(255, 255, 255, 0.3);
	border-radius: 40rpx;
	transition: all 0.3s;

	&:active {
		background: rgba(255, 255, 255, 0.1);
	}
}

.trial-icon {
	font-size: 28rpx;
	color: #4A90D9;
}

.trial-text {
	font-size: 26rpx;
	color: #fff;
}

/* 添加老师微信入口 */
.wechat-entrance {
	display: flex;
	align-items: center;
	gap: 8rpx;
	margin-top: 16rpx;
	padding: 12rpx 28rpx;
	border: 1px solid rgba(255, 255, 255, 0.25);
	border-radius: 36rpx;
	transition: all 0.3s;

	&:active {
		background: rgba(255, 255, 255, 0.1);
	}
}

.wechat-icon {
	font-size: 26rpx;
}

.wechat-text {
	font-size: 24rpx;
	color: rgba(255, 255, 255, 0.85);
}

/* === 通用区块 === */
.section {
	padding: 0 32rpx;
	margin-bottom: 24rpx;
}

.section-title {
	font-size: 34rpx;
	font-weight: 700;
	color: #1a1a2e;
	display: block;
	padding: 32rpx 0 24rpx;
}

.section-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	.section-title {
		padding: 32rpx 0 24rpx 0;
	}
}

.section-more {
	font-size: 24rpx;
	color: #4A90D9;
	padding: 32rpx 0 24rpx;
}

/* === 卖点 === */
.sell-points-section {
	background: #fff;
	margin-top: -40rpx;
	border-radius: 32rpx 32rpx 0 0;
	position: relative;
	z-index: 2;
	padding-top: 8rpx;
}

.sell-points-grid {
	display: grid;
	grid-template-columns: 1fr 1fr;
	gap: 16rpx;
	padding-bottom: 24rpx;
}

.sell-point-card {
	background: #f5f6fa;
	border-radius: 16rpx;
	padding: 24rpx 20rpx;
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 12rpx;
	animation: fadeIn 0.4s ease-out backwards;
}

.sell-point-icon {
	width: 64rpx;
	height: 64rpx;
	background: linear-gradient(135deg, #4A90D9, #357ABD);
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
}

.icon-text {
	font-size: 30rpx;
}

.sell-point-text {
	font-size: 24rpx;
	color: #333;
	text-align: center;
	line-height: 1.4;
}

/* === 适合人群 === */
.audience-section {
	background: #fff;
	padding-bottom: 16rpx;
}

.audience-tags {
	display: flex;
	flex-wrap: wrap;
	gap: 16rpx;
}

.audience-tag {
	padding: 12rpx 28rpx;
	background: linear-gradient(135deg, #e8f4fd, #f0e6ff);
	color: #4A90D9;
	font-size: 24rpx;
	border-radius: 32rpx;
}

/* === 学习成果 === */
.outcome-section {
	background: #fff;
	padding-bottom: 24rpx;
}

.outcome-list {
	display: flex;
	flex-direction: column;
	gap: 16rpx;
}

.outcome-item {
	display: flex;
	align-items: center;
	gap: 16rpx;
}

.outcome-check {
	width: 40rpx;
	height: 40rpx;
	background: linear-gradient(135deg, #52c41a, #73d13d);
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
}

.check-icon {
	font-size: 22rpx;
	color: #fff;
	font-weight: 700;
}

.outcome-text {
	font-size: 26rpx;
	color: #333;
}

/* === 老师 === */
.teacher-section {
	background: #fff;
	padding-bottom: 24rpx;
}

.teacher-card {
	display: flex;
	gap: 24rpx;
	align-items: center;
}

.teacher-avatar {
	width: 120rpx;
	height: 120rpx;
	border-radius: 50%;
	flex-shrink: 0;
	border: 4rpx solid #e8f4fd;
}

.teacher-info {
	flex: 1;
	display: flex;
	flex-direction: column;
	gap: 6rpx;
}

.teacher-name {
	font-size: 30rpx;
	font-weight: 600;
	color: #1a1a2e;
}

.teacher-title {
	font-size: 24rpx;
	color: #4A90D9;
}

.teacher-desc {
	font-size: 22rpx;
	color: #666;
	line-height: 1.5;
}

/* === 大纲 === */
.syllabus-section {
	background: #fff;
	padding-bottom: 24rpx;
}

.syllabus-preview {
	display: flex;
	flex-direction: column;
	gap: 12rpx;
}

.chapter-item {
	display: flex;
	align-items: center;
	gap: 20rpx;
	padding: 20rpx 24rpx;
	background: #f5f6fa;
	border-radius: 12rpx;
}

.chapter-num {
	width: 48rpx;
	height: 48rpx;
	background: linear-gradient(135deg, #4A90D9, #357ABD);
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 22rpx;
	font-weight: 700;
	color: #fff;
	flex-shrink: 0;
}

.chapter-info {
	flex: 1;
	display: flex;
	flex-direction: column;
	gap: 4rpx;
}

.chapter-name {
	font-size: 26rpx;
	font-weight: 500;
	color: #1a1a2e;
}

.chapter-count {
	font-size: 22rpx;
	color: #999;
}

/* === 学员反馈 === */
.review-section {
	background: #fff;
	padding-bottom: 24rpx;
}

.review-scroll {
	white-space: nowrap;
	padding-bottom: 16rpx;
}

.review-card {
	display: inline-block;
	width: 480rpx;
	background: #f5f6fa;
	border-radius: 16rpx;
	padding: 24rpx;
	margin-right: 20rpx;
	white-space: normal;
	vertical-align: top;
}

.review-header {
	display: flex;
	align-items: center;
	gap: 16rpx;
	margin-bottom: 12rpx;
}

.review-avatar {
	width: 64rpx;
	height: 64rpx;
	border-radius: 50%;
	flex-shrink: 0;
}

.review-user {
	display: flex;
	flex-direction: column;
	gap: 4rpx;
}

.review-name {
	font-size: 26rpx;
	font-weight: 500;
	color: #1a1a2e;
}

.review-content {
	font-size: 24rpx;
	color: #555;
	line-height: 1.6;
	display: -webkit-box;
	-webkit-line-clamp: 3;
	-webkit-box-orient: vertical;
	overflow: hidden;
}

.review-tags {
	display: flex;
	flex-wrap: wrap;
	gap: 8rpx;
	margin-top: 12rpx;
}

.review-tag {
	padding: 4rpx 16rpx;
	background: linear-gradient(135deg, #e8f4fd, #f0e6ff);
	color: #4A90D9;
	font-size: 20rpx;
	border-radius: 20rpx;
}

/* === 底部操作 === */
.bottom-action-section {
	padding: 0 32rpx;
	margin-bottom: 140rpx;
}

.action-card {
	background: linear-gradient(135deg, #1a1a2e, #0f3460);
	border-radius: 24rpx;
	padding: 48rpx 36rpx;
	text-align: center;
}

.action-title {
	font-size: 34rpx;
	font-weight: 700;
	color: #fff;
	display: block;
	margin-bottom: 8rpx;
}

.action-desc {
	font-size: 24rpx;
	color: rgba(255, 255, 255, 0.7);
	display: block;
	margin-bottom: 32rpx;
}

.action-buttons {
	display: flex;
	gap: 24rpx;
	justify-content: center;
}

.btn-trial {
	flex: 1;
	height: 80rpx;
	border: 2rpx solid rgba(255, 255, 255, 0.5);
	background: transparent;
	color: #fff;
	font-size: 28rpx;
	border-radius: 40rpx;
	display: flex;
	align-items: center;
	justify-content: center;

	&:active {
		background: rgba(255, 255, 255, 0.1);
	}
}

.btn-buy {
	flex: 1;
	height: 80rpx;
	background: linear-gradient(135deg, #f5222d, #ff4d4f);
	color: #fff;
	font-size: 28rpx;
	font-weight: 600;
	border-radius: 40rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	box-shadow: 0 8rpx 24rpx rgba(245, 34, 45, 0.3);

	&:active {
		opacity: 0.9;
		transform: scale(0.98);
	}
}

/* === 悬浮底部栏 === */
.fixed-bottom-bar {
	position: fixed;
	bottom: 0;
	left: 0;
	right: 0;
	height: 100rpx;
	background: #fff;
	display: flex;
	align-items: center;
	padding: 0 32rpx;
	padding-bottom: env(safe-area-inset-bottom, 0);
	box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.08);
	z-index: 100;
}

.bar-price {
	display: flex;
	flex-direction: column;
	gap: 2rpx;
	margin-right: 24rpx;
}

.bar-price-current {
	font-size: 34rpx;
	font-weight: 800;
	color: #f5222d;
}

.bar-price-original {
	font-size: 20rpx;
	color: #999;
	text-decoration: line-through;
}

.bar-buttons {
	flex: 1;
	display: flex;
	gap: 16rpx;
}

.bar-btn {
	flex: 1;
	height: 72rpx;
	border-radius: 36rpx;
	font-size: 26rpx;
	display: flex;
	align-items: center;
	justify-content: center;
}

.bar-btn-trial {
	border: 2rpx solid #4A90D9;
	color: #4A90D9;
	background: #fff;
}

.bar-btn-buy {
	background: linear-gradient(135deg, #f5222d, #ff4d4f);
	color: #fff;
	font-weight: 600;
	box-shadow: 0 4rpx 16rpx rgba(245, 34, 45, 0.3);
}

.bottom-safe {
	height: 20rpx;
}

/* === 动画 === */
@keyframes fadeIn {
	from {
		opacity: 0;
		transform: translateY(20rpx);
	}
	to {
		opacity: 1;
		transform: translateY(0);
	}
}
</style>
