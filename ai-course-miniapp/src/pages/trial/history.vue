<template>
	<view class="history-page">
		<Loading v-if="loading" text="加载试听记录..." fullscreen />

		<template v-else>
			<!-- 空状态 -->
			<view class="empty-state" v-if="records.length === 0">
				<text class="empty-icon">📺</text>
				<text class="empty-text">还没有试听记录</text>
				<button class="go-trial-btn" @tap="goToTrial">去看试听课</button>
			</view>

			<!-- 记录列表 -->
			<view class="record-list" v-else>
				<view
					class="record-card"
					v-for="item in records"
					:key="item.id"
					@tap="goToDetail(item)"
				>
					<!-- 封面 -->
					<view class="cover-wrapper">
						<image
							class="cover-img"
							:src="item.lessonCoverImage || '/static/default-cover.png'"
							mode="aspectFill"
						/>
						<!-- 完成徽标 -->
						<view class="badge-completed" v-if="item.isCompleted">
							<text class="badge-text">已完成</text>
						</view>
						<!-- 外链标签 -->
						<view class="badge-external" v-else-if="item.lessonType === 'external'">
							<text class="badge-text">外链</text>
						</view>
					</view>

					<!-- 内容 -->
					<view class="record-info">
						<text class="lesson-title">{{ item.lessonTitle }}</text>

						<!-- 进度条（仅视频类型） -->
						<view class="progress-wrap" v-if="item.lessonType === 'video' && item.lessonDuration > 0">
							<view class="progress-bar">
								<view
									class="progress-fill"
									:style="{ width: getPercent(item) + '%' }"
								></view>
							</view>
							<text class="progress-text">
								{{ formatDuration(item.watchDuration || 0) }} / {{ formatDuration(item.lessonDuration) }}
								· {{ getPercent(item) }}%
							</text>
						</view>

						<!-- 外链类型 -->
						<text class="external-hint" v-else-if="item.lessonType === 'external'">
							点击跳转至第三方平台
						</text>

						<!-- 状态 & 时间 -->
						<view class="record-meta">
							<text class="record-status" :class="statusClass(item)">
								{{ statusText(item) }}
							</text>
							<text class="record-time" v-if="item.lastWatchAt">
								{{ formatDate(item.lastWatchAt, 'MM/DD HH:mm') }}
							</text>
						</view>
					</view>

					<text class="arrow-icon">›</text>
				</view>
			</view>

			<view class="bottom-safe"></view>
		</template>
	</view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getMyTrialRecords } from '@/api/trial'
import { formatDuration, formatDate } from '@/utils/format'
import Loading from '@/components/Loading.vue'

const loading = ref(true)
const records = ref([])

onMounted(fetchRecords)

// 每次进入页面（含从详情页返回）都刷新
onShow(() => {
	if (!loading.value) {
		fetchRecords()
	}
})

async function fetchRecords() {
	loading.value = true
	try {
		const data = await getMyTrialRecords()
		records.value = Array.isArray(data) ? data : []
	} catch (e) {
		console.error('加载试听记录失败:', e)
		uni.showToast({ title: '加载失败', icon: 'none' })
	} finally {
		loading.value = false
	}
}

function getPercent(item) {
	if (!item.lessonDuration || item.lessonDuration === 0) return 0
	return Math.min(100, Math.round((item.watchDuration || 0) / item.lessonDuration * 100))
}

function statusText(item) {
	if (item.isCompleted) return '已完成'
	if (item.action === 'watching' || (item.watchDuration || 0) > 0) return '观看中'
	return '已预约'
}

function statusClass(item) {
	if (item.isCompleted) return 'status-done'
	if (item.action === 'watching' || (item.watchDuration || 0) > 0) return 'status-watching'
	return 'status-reserve'
}

function goToDetail(item) {
	if (item.lessonType === 'external') {
		uni.navigateTo({ url: `/pages/trial/detail?id=${item.lessonId}&external=1` })
	} else {
		uni.navigateTo({ url: `/pages/trial/detail?id=${item.lessonId}` })
	}
}

function goToTrial() {
	uni.switchTab({ url: '/pages/trial/list' })
}
</script>

<style lang="scss" scoped>
.history-page {
	min-height: 100vh;
	background: #f5f6fa;
}

/* 空状态 */
.empty-state {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding-top: 160rpx;
	gap: 24rpx;
}

.empty-icon {
	font-size: 80rpx;
}

.empty-text {
	font-size: 28rpx;
	color: #999;
}

.go-trial-btn {
	margin-top: 16rpx;
	padding: 0 48rpx;
	height: 72rpx;
	line-height: 72rpx;
	background: linear-gradient(135deg, #4A90D9, #357ABD);
	color: #fff;
	font-size: 28rpx;
	border-radius: 36rpx;
}

/* 列表 */
.record-list {
	padding: 24rpx 32rpx;
}

.record-card {
	background: #fff;
	border-radius: 20rpx;
	margin-bottom: 24rpx;
	display: flex;
	align-items: center;
	gap: 24rpx;
	padding: 20rpx 20rpx 20rpx 20rpx;
	box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.05);

	&:active {
		opacity: 0.85;
	}
}

/* 封面 */
.cover-wrapper {
	flex-shrink: 0;
	width: 160rpx;
	height: 120rpx;
	border-radius: 12rpx;
	overflow: hidden;
	position: relative;
	background: #f0f0f0;
}

.cover-img {
	width: 100%;
	height: 100%;
	display: block;
}

.badge-completed,
.badge-external {
	position: absolute;
	bottom: 0;
	left: 0;
	right: 0;
	padding: 4rpx 0;
	text-align: center;
}

.badge-completed {
	background: rgba(74, 144, 217, 0.85);
}

.badge-external {
	background: rgba(255, 152, 0, 0.85);
}

.badge-text {
	font-size: 18rpx;
	color: #fff;
}

/* 课程信息 */
.record-info {
	flex: 1;
	min-width: 0;
	display: flex;
	flex-direction: column;
	gap: 10rpx;
}

.lesson-title {
	font-size: 28rpx;
	font-weight: 600;
	color: #1a1a2e;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
}

/* 进度条 */
.progress-wrap {
	display: flex;
	flex-direction: column;
	gap: 6rpx;
}

.progress-bar {
	height: 6rpx;
	background: #eee;
	border-radius: 3rpx;
	overflow: hidden;
}

.progress-fill {
	height: 100%;
	background: linear-gradient(90deg, #4A90D9, #6BA5E7);
	border-radius: 3rpx;
	transition: width 0.3s;
}

.progress-text {
	font-size: 20rpx;
	color: #999;
}

.external-hint {
	font-size: 22rpx;
	color: #FF9800;
}

/* 状态行 */
.record-meta {
	display: flex;
	align-items: center;
	justify-content: space-between;
}

.record-status {
	font-size: 22rpx;
	padding: 4rpx 14rpx;
	border-radius: 20rpx;
}

.status-done {
	background: #e8f5e9;
	color: #2e7d32;
}

.status-watching {
	background: #e3f2fd;
	color: #1565C0;
}

.status-reserve {
	background: #fff3e0;
	color: #e65100;
}

.record-time {
	font-size: 20rpx;
	color: #bbb;
}

.arrow-icon {
	font-size: 32rpx;
	color: #ccc;
	flex-shrink: 0;
}

.bottom-safe {
	height: 40rpx;
}
</style>
