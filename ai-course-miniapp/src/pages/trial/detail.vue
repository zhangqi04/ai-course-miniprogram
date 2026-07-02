<template>
	<view class="trial-detail-page">
		<!-- 加载 -->
		<Loading v-if="loading" text="加载中..." fullscreen />

		<template v-else>
			<!-- ===== 外部链接跳转页 ===== -->
			<view class="external-page" v-if="isExternal && lesson">
				<view class="external-card">
					<!-- image 不支持子节点，用 wrapper + 绝对定位叠层 -->
					<view class="external-cover-wrapper">
						<image class="external-cover" :src="lesson.coverImage || '/static/default-cover.png'" mode="aspectFill" />
						<view class="external-play-icon">
							<text class="external-play-triangle">▶</text>
						</view>
					</view>
					<text class="external-title">{{ lesson.title }}</text>
					<text class="external-summary" v-if="lesson.summary">{{ lesson.summary }}</text>
					<button class="external-btn" @tap="goExternalLink">跳转至小鹅通试听</button>
					<text class="external-tip">将跳转至第三方平台完成试听</text>
				</view>
			</view>

			<!-- ===== 视频播放页 ===== -->
			<template v-else-if="lesson">
				<view class="video-page">
					<!-- 视频播放区域 -->
					<view class="video-container">
						<video
							id="trialVideo"
							class="trial-video"
							:src="lesson.videoUrl"
							:poster="lesson.coverImage"
							object-fit="contain"
							:controls="true"
							:autoplay="false"
							:show-play-btn="true"
							@play="onVideoPlay"
							@pause="onVideoPause"
							@ended="onVideoEnded"
							@timeupdate="onTimeUpdate"
							@error="onVideoError"
							ref="videoRef"
						></video>

						<!-- 自定义播放控制（非全屏时显示） -->
						<view class="video-info-bar">
							<text class="video-title">{{ lesson.title }}</text>
							<text class="video-duration">{{ formatDuration(lesson.duration) }}</text>
						</view>
					</view>
				</view>

				<!-- 课程简介 -->
				<view class="detail-section">
					<text class="detail-title">课程简介</text>
					<text class="detail-summary">{{ lesson.summary || '暂无简介' }}</text>
				</view>

				<!-- 观看进度 -->
				<view class="progress-section" v-if="watchDuration > 0">
					<text class="progress-label">本次观看</text>
					<view class="progress-bar">
						<view class="progress-fill" :style="{ width: watchPercentage + '%' }"></view>
					</view>
					<text class="progress-text">
						{{ formatDuration(watchDuration) }} / {{ formatDuration(lesson.duration || 0) }}
					</text>
				</view>

				<!-- 底部引导 -->
				<view class="detail-guide">
					<button class="guide-btn guide-coupon" @tap="goToCoupon">领取优惠券</button>
					<button class="guide-btn guide-buy" @tap="goToBuy">立即报名</button>
				</view>
			</template>

			<!-- 数据为空 -->
			<view class="empty-state" v-else>
				<text class="empty-icon">🎬</text>
				<text>试听课程未找到</text>
			</view>
		</template>
	</view>
</template>


<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { getTrialLessonDetail, saveTrialRecord, getMyTrialRecords } from '@/api/trial'
import { track } from '@/api/action'
import { formatDuration } from '@/utils/format'
import { isLoggedIn } from '@/utils/auth'
import Loading from '@/components/Loading.vue'

const loading = ref(true)
const lesson = ref(null)
const isExternal = ref(false)
const isPlaying = ref(false)
const watchDuration = ref(0)
const watchTimer = ref(null)
const WATCH_REPORT_INTERVAL = 15 // 每15秒上报一次

onMounted(async () => {
	const pages = getCurrentPages()
	const currentPage = pages[pages.length - 1]
	const options = currentPage?.$page?.options || currentPage?.options || {}

	isExternal.value = options.external === '1'

	try {
		const id = options.id
		if (!id) {
			// 尝试从本地存储获取外链
			if (isExternal.value) {
				const link = uni.getStorageSync('pendingExternalLink')
				lesson.value = {
					id: 0,
					title: '外部试听课程',
					summary: '点击下方按钮跳转至小鹅通完成试听',
					externalLink: link,
					coverImage: '/static/default-cover.png'
				}
				loading.value = false
				return
			}
			uni.showToast({ title: '参数错误', icon: 'none' })
			loading.value = false
			return
		}

		const data = await getTrialLessonDetail(id)
		if (data) {
			lesson.value = data
		}

		// 进入试听页 -> 上报 reserve
		if (isLoggedIn() && id) {
			saveTrialRecord({
				lessonId: Number(id),
				action: 'reserve',
				watchDuration: 0,
				watchPercentage: 0
			}).catch(() => {})
		}

		// 续播：恢复上次观看进度（仅视频类型、已登录）
		if (isLoggedIn() && id && !isExternal.value && lesson.value?.duration > 0) {
			try {
				const records = await getMyTrialRecords()
				const record = (records?.records || records || []).find(
					r => r.lessonId === Number(id)
				)
				if (record && record.watchPercentage > 5) {
					const seekTime = Math.floor(lesson.value.duration * record.watchPercentage / 100)
					setTimeout(() => {
						uni.createVideoContext('trialVideo').seek(seekTime)
						const mm = Math.floor(seekTime / 60)
						const ss = String(seekTime % 60).padStart(2, '0')
						uni.showToast({ title: `续播 ${mm}:${ss} 处`, icon: 'none', duration: 2000 })
					}, 600)
				}
			} catch {}
		}
	} catch (e) {
		console.error('加载试听详情失败:', e)
		uni.showToast({ title: '加载失败', icon: 'none' })
	} finally {
		loading.value = false
	}
})

onUnmounted(() => {
	stopWatchTimer()
})

// === 视频播放控制 ===
function onVideoPlay() {
	isPlaying.value = true
	startWatchTimer()
	track('click_trial', {
		value: String(lesson.value?.id || ''),
		extra: { lessonTitle: lesson.value?.title, action: 'play' }
	})
}

function onVideoPause() {
	isPlaying.value = false
	stopWatchTimer()
}

function onVideoEnded() {
	isPlaying.value = false
	stopWatchTimer()
	// 记录完成观看
	if (lesson.value) {
		track('click_trial', {
			value: String(lesson.value.id),
			extra: { lessonTitle: lesson.value.title, action: 'completed' }
		})
	}
	uni.showToast({ title: '试听完成！', icon: 'success' })
}

function onTimeUpdate(e) {
	// 可在这里实时更新进度
}

function onVideoError(e) {
	console.error('视频播放错误:', e)
	uni.showToast({ title: '视频加载失败', icon: 'none' })
}

// === 试听计时 ===
function startWatchTimer() {
	stopWatchTimer()
	watchTimer.value = setInterval(() => {
		watchDuration.value++
		// 每15秒自动上报一次观看时长
		if (watchDuration.value % WATCH_REPORT_INTERVAL === 0) {
			reportWatchProgress()
		}
	}, 1000)
}

function stopWatchTimer() {
	if (watchTimer.value) {
		clearInterval(watchTimer.value)
		watchTimer.value = null
	}
	// 离开页面时上报最终时长
	if (watchDuration.value > 0) {
		reportWatchProgress()
	}
}

function reportWatchProgress() {
	const duration = lesson.value?.duration || 0
	const percentage = duration > 0 ? Math.min(100, Math.round((watchDuration.value / duration) * 100)) : 0
	// 上报到后端试听记录
	if (lesson.value?.id && isLoggedIn()) {
		saveTrialRecord({
			lessonId: lesson.value.id,
			action: 'watching',
			watchDuration: watchDuration.value,
			watchPercentage: percentage
		}).catch(() => {})
	}
	track('click_trial', {
		value: String(lesson.value?.id || ''),
		extra: {
			lessonTitle: lesson.value?.title,
			watchDuration: watchDuration.value,
			watchPercentage: percentage
		}
	})
}

// 观看百分比（响应式）
const watchPercentage = computed(() => {
	if (watchDuration.value > 0 && lesson.value?.duration > 0) {
		return Math.min(100, Math.round((watchDuration.value / lesson.value.duration) * 100))
	}
	return 0
})

// === 页面跳转 ===
function goExternalLink() {
	const link = lesson.value?.externalLink
	if (link) {
		track('click_trial', {
			value: String(lesson.value.id),
			extra: { action: 'external_jump' }
		})
		// #ifdef MP-WEIXIN
		if (link.startsWith('http://') || link.startsWith('https://')) {
			// 网页链接：复用 webview 页面打开
			uni.setStorageSync('pendingBuyUrl', link)
			uni.navigateTo({ url: '/pages/buy/webview' })
		} else {
			// 小程序路径：跳转至小鹅通小程序（需在后台配置 appId）
			uni.navigateToMiniProgram({
				appId: '', // 小鹅通小程序 appId
				path: link,
				fail: () => {
					// 降级：复制链接
					uni.setClipboardData({ data: link })
					uni.showToast({ title: '链接已复制', icon: 'none' })
				}
			})
		}
		// #endif
	}
}

function goToCoupon() {
	track('click_signup', { page: '/pages/trial/detail', extra: { action: 'go_coupon' } })
	track('click_coupon', { page: '/pages/trial/detail' })
	uni.switchTab({ url: '/pages/coupon/claim' })
}

function goToBuy() {
	track('click_signup', { page: '/pages/trial/detail', extra: { action: 'go_buy' } })
	track('click_buy', { page: '/pages/trial/detail' })
	uni.navigateTo({ url: '/pages/buy/index' })
}
</script>

<style lang="scss" scoped>
.trial-detail-page {
	min-height: 100vh;
	background: #f5f6fa;
}

/* === 视频页 === */
.video-container {
	background: #000;
	position: relative;
}

.trial-video {
	width: 100%;
	height: 480rpx;
	display: block;
}

.video-info-bar {
	position: absolute;
	bottom: 0;
	left: 0;
	right: 0;
	padding: 16rpx 24rpx;
	background: linear-gradient(transparent, rgba(0, 0, 0, 0.7));
	display: flex;
	justify-content: space-between;
	align-items: center;
}

.video-title {
	font-size: 26rpx;
	color: #fff;
	font-weight: 500;
	flex: 1;
	margin-right: 16rpx;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
}

.video-duration {
	font-size: 22rpx;
	color: rgba(255, 255, 255, 0.8);
}

/* === 详情区域 === */
.detail-section {
	background: #fff;
	padding: 32rpx 32rpx;
	margin-bottom: 16rpx;
}

.detail-title {
	font-size: 32rpx;
	font-weight: 600;
	color: #1a1a2e;
	display: block;
	margin-bottom: 16rpx;
}

.detail-summary {
	font-size: 26rpx;
	color: #555;
	line-height: 1.6;
}

/* === 进度 === */
.progress-section {
	background: #fff;
	padding: 24rpx 32rpx;
	margin-bottom: 16rpx;
	display: flex;
	align-items: center;
	gap: 16rpx;
}

.progress-label {
	font-size: 24rpx;
	color: #666;
	flex-shrink: 0;
}

.progress-bar {
	flex: 1;
	height: 8rpx;
	background: #eee;
	border-radius: 4rpx;
	overflow: hidden;
}

.progress-fill {
	height: 100%;
	background: linear-gradient(90deg, #4A90D9, #6BA5E7);
	border-radius: 4rpx;
	transition: width 0.3s;
}

.progress-text {
	font-size: 20rpx;
	color: #999;
	flex-shrink: 0;
}

/* === 引导按钮 === */
.detail-guide {
	display: flex;
	gap: 16rpx;
	padding: 32rpx;
}

.guide-btn {
	flex: 1;
	height: 80rpx;
	border-radius: 40rpx;
	font-size: 28rpx;
	display: flex;
	align-items: center;
	justify-content: center;
}

.guide-coupon {
	background: #fff;
	border: 2rpx solid #4A90D9;
	color: #4A90D9;
}

.guide-buy {
	background: linear-gradient(135deg, #f5222d, #ff4d4f);
	color: #fff;
	font-weight: 600;
	box-shadow: 0 8rpx 24rpx rgba(245, 34, 45, 0.3);
}

/* === 外链页 === */
.external-page {
	display: flex;
	align-items: center;
	justify-content: center;
	min-height: 100vh;
	padding: 32rpx;
}

.external-card {
	background: #fff;
	border-radius: 24rpx;
	padding: 40rpx 32rpx;
	text-align: center;
	width: 100%;
	max-width: 600rpx;
	box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.08);
}

.external-cover-wrapper {
	width: 200rpx;
	height: 200rpx;
	border-radius: 24rpx;
	margin: 0 auto 24rpx;
	background: #f0f0f0;
	position: relative;
	overflow: hidden;
}

.external-cover {
	width: 200rpx;
	height: 200rpx;
	border-radius: 24rpx;
	display: block;
}

.external-play-icon {
	position: absolute;
	top: 50%;
	left: 50%;
	transform: translate(-50%, -50%);
	width: 72rpx;
	height: 72rpx;
	background: rgba(74, 144, 217, 0.9);
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
}

.external-play-triangle {
	font-size: 28rpx;
	color: #fff;
	margin-left: 6rpx;
}

.external-title {
	font-size: 32rpx;
	font-weight: 600;
	color: #1a1a2e;
	display: block;
	margin-bottom: 12rpx;
}

.external-summary {
	font-size: 24rpx;
	color: #666;
	display: block;
	line-height: 1.5;
	margin-bottom: 32rpx;
}

.external-btn {
	width: 100%;
	height: 80rpx;
	background: linear-gradient(135deg, #4A90D9, #357ABD);
	color: #fff;
	font-size: 28rpx;
	font-weight: 600;
	border-radius: 40rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	box-shadow: 0 8rpx 24rpx rgba(74, 144, 217, 0.3);
}

.external-tip {
	font-size: 22rpx;
	color: #bbb;
	display: block;
	margin-top: 16rpx;
}
</style>
