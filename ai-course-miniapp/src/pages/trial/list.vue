<template>
	<view class="trial-list-page">
		<!-- 加载状态 -->
		<Loading v-if="loading" text="加载试听课..." />

		<template v-else>
			<!-- 顶部 Banner -->
			<view class="banner-section">
				<text class="banner-title">免费试听</text>
				<text class="banner-desc">先试听再报名，放心选择好课程</text>
			</view>

			<!-- 试听课列表 -->
			<view class="lesson-list">
				<view
					class="lesson-card fade-in"
					v-for="(lesson, idx) in lessons"
					:key="lesson.id"
					:style="{ animationDelay: idx * 0.08 + 's' }"
					@tap="goToDetail(lesson)"
				>
					<!-- 封面图：image 不支持子节点，用 wrapper + 绝对定位叠层 -->
					<view class="lesson-cover-wrapper">
						<image
							class="lesson-cover"
							:src="lesson.coverImage || '/static/default-cover.png'"
							mode="aspectFill"
						/>
						<!-- 播放图标 -->
						<view class="play-overlay">
							<view class="play-icon">
								<text class="play-triangle">▶</text>
							</view>
						</view>
						<!-- 时长标签 -->
						<view class="duration-tag" v-if="lesson.duration > 0">
							<text class="duration-text">{{ formatDuration(lesson.duration) }}</text>
						</view>
						<!-- 类型标签 -->
						<view class="lesson-type-tag">
							<text>{{ lesson.lessonType === 'external' ? '外链' : '视频' }}</text>
						</view>
					</view>

					<!-- 课程信息 -->
					<view class="lesson-info">
						<text class="lesson-title">{{ lesson.title }}</text>
						<text class="lesson-summary" v-if="lesson.summary">{{ lesson.summary }}</text>
						<view class="lesson-meta">
							<text class="lesson-order">课程 {{ lesson.sortOrder }}</text>
							<view class="lesson-action">
								<text class="lesson-play-text">立即试听</text>
								<text class="arrow-icon">›</text>
							</view>
						</view>
					</view>
				</view>
			</view>

			<!-- 空状态 -->
			<view class="empty-state" v-if="lessons.length === 0 && !loading">
				<text class="empty-icon">📚</text>
				<text>暂无试听课程</text>
			</view>

			<!-- 触底加载更多 -->
			<view class="load-more" v-if="hasMore">
				<Loading text="加载更多..." />
			</view>

			<!-- 底部安全区 -->
			<view class="bottom-safe"></view>
		</template>
	</view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onReachBottom } from '@dcloudio/uni-app'
import { getTrialLessons } from '@/api/trial'
import { track } from '@/api/action'
import { formatDuration } from '@/utils/format'
import Loading from '@/components/Loading.vue'

const lessons = ref([])
const loading = ref(true)
const page = ref(1)
const hasMore = ref(false)
const total = ref(0)
const PAGE_SIZE = 20

onMounted(async () => {
	track('view_trial')
	await loadLessons()
})

// 页面触底加载更多
onReachBottom(() => {
	if (hasMore.value && !loading.value) {
		page.value++
		loadLessons()
	}
})

async function loadLessons() {
	try {
		const res = await getTrialLessons(page.value, PAGE_SIZE)
		const records = res.records || []
		total.value = res.total || 0
		hasMore.value = records.length >= PAGE_SIZE

		if (page.value === 1) {
			lessons.value = records
		} else {
			lessons.value = [...lessons.value, ...records]
		}
	} catch (e) {
		console.error('加载试听课失败:', e)
		uni.showToast({ title: '加载失败', icon: 'none' })
	} finally {
		loading.value = false
	}
}

function goToDetail(lesson) {
	track('click_trial', {
		value: String(lesson.id),
		extra: { lessonTitle: lesson.title }
	})

	if (lesson.lessonType === 'external' && lesson.externalLink) {
		// 外链跳转（小鹅通试听页）
		uni.setStorageSync('pendingExternalLink', lesson.externalLink)
		uni.navigateTo({ url: `/pages/trial/detail?id=${lesson.id}&external=1` })
	} else {
		uni.navigateTo({ url: `/pages/trial/detail?id=${lesson.id}` })
	}
}
</script>

<style lang="scss" scoped>
.trial-list-page {
	min-height: 100vh;
	background: #f5f6fa;
}

.banner-section {
	background: linear-gradient(135deg, #1a1a2e, #16213e);
	padding: 48rpx 32rpx 64rpx;
	text-align: center;
}

.banner-title {
	font-size: 42rpx;
	font-weight: 800;
	color: #fff;
	display: block;
	margin-bottom: 12rpx;
}

.banner-desc {
	font-size: 26rpx;
	color: rgba(255, 255, 255, 0.7);
}

.lesson-list {
	padding: 0 32rpx;
	margin-top: -32rpx;
	position: relative;
	z-index: 2;
}

.lesson-card {
	background: #fff;
	border-radius: 20rpx;
	margin-bottom: 24rpx;
	overflow: hidden;
	box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.06);
	animation: fadeIn 0.3s ease-out backwards;

	&:active {
		transform: scale(0.98);
	}
}

.lesson-cover-wrapper {
	width: 100%;
	height: 320rpx;
	position: relative;
	background: #f0f0f0;
	overflow: hidden;
}

.lesson-cover {
	width: 100%;
	height: 320rpx;
	display: block;
}

.play-overlay {
	position: absolute;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background: rgba(0, 0, 0, 0.2);
	display: flex;
	align-items: center;
	justify-content: center;
}

.play-icon {
	width: 80rpx;
	height: 80rpx;
	background: rgba(255, 255, 255, 0.9);
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
}

.play-triangle {
	font-size: 32rpx;
	color: #4A90D9;
	margin-left: 6rpx;
}

.duration-tag {
	position: absolute;
	bottom: 12rpx;
	right: 12rpx;
	background: rgba(0, 0, 0, 0.6);
	padding: 4rpx 12rpx;
	border-radius: 8rpx;
}

.duration-text {
	font-size: 22rpx;
	color: #fff;
}

.lesson-type-tag {
	position: absolute;
	top: 12rpx;
	left: 12rpx;
	background: rgba(74, 144, 217, 0.85);
	padding: 4rpx 14rpx;
	border-radius: 8rpx;
	font-size: 20rpx;
	color: #fff;
}

.lesson-info {
	padding: 24rpx;
}

.lesson-title {
	font-size: 30rpx;
	font-weight: 600;
	color: #1a1a2e;
	display: block;
	margin-bottom: 8rpx;
}

.lesson-summary {
	font-size: 24rpx;
	color: #666;
	display: block;
	line-height: 1.5;
	margin-bottom: 16rpx;
}

.lesson-meta {
	display: flex;
	justify-content: space-between;
	align-items: center;
}

.lesson-order {
	font-size: 22rpx;
	color: #999;
}

.lesson-action {
	display: flex;
	align-items: center;
	gap: 4rpx;
}

.lesson-play-text {
	font-size: 24rpx;
	color: #4A90D9;
	font-weight: 500;
}

.arrow-icon {
	font-size: 28rpx;
	color: #4A90D9;
}

.load-more {
	padding: 32rpx 0;
}

.bottom-safe {
	height: 40rpx;
}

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
