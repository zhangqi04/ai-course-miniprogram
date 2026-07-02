<template>
	<view class="syllabus-page">
		<Loading v-if="loading" text="加载课程大纲..." />

		<template v-else>
			<!-- 顶部课程信息 -->
			<view class="course-header" v-if="courseInfo">
				<text class="course-name">{{ courseInfo.courseName }}</text>
				<view class="course-price">
					<text class="price-current">¥{{ formatPrice(courseInfo.price) }}</text>
					<text class="price-original" v-if="courseInfo.originalPrice">¥{{ formatPrice(courseInfo.originalPrice) }}</text>
				</view>
			</view>

			<!-- 大纲进度 -->
			<view class="syllabus-stats">
				<text class="stats-text">共 {{ syllabus.length }} 个章节</text>
				<view class="stats-dots">
					<view
						class="stat-dot"
						v-for="(_, idx) in syllabus"
						:key="idx"
						:class="{ active: expandedIndex === idx }"
					></view>
				</view>
			</view>

			<!-- 章节列表 -->
			<view class="syllabus-list">
				<view
					class="chapter-card"
					v-for="(chapter, idx) in syllabus"
					:key="chapter.id"
					:class="{ expanded: expandedIndex === idx }"
				>
					<view class="chapter-header" @tap="toggleChapter(idx)">
						<view class="chapter-number">
							<text class="chapter-num-text">{{ padNum(idx + 1) }}</text>
						</view>
						<view class="chapter-info">
							<text class="chapter-name">{{ chapter.chapterName }}</text>
							<view class="chapter-meta">
								<text class="chapter-lessons">{{ chapter.lessonCount || 0 }} 节课</text>
								<text class="chapter-duration" v-if="chapter.duration">{{ chapter.duration }}</text>
							</view>
						</view>
						<view class="chapter-arrow" :class="{ open: expandedIndex === idx }">
							<text class="arrow-icon">▼</text>
						</view>
					</view>

					<!-- 章节内容（展开） -->
					<view class="chapter-content" v-if="expandedIndex === idx">
						<view
							class="lesson-item"
							v-for="(lesson, lidx) in chapter.content"
							:key="lidx"
						>
							<view class="lesson-bullet"></view>
							<view class="lesson-info">
								<text class="lesson-title">{{ lesson.title }}</text>
								<text class="lesson-summary" v-if="lesson.summary">{{ lesson.summary }}</text>
							</view>
						</view>
						<view class="chapter-homework" v-if="chapter.homeworkDesc">
							<text class="homework-icon">📝</text>
							<text class="homework-text">{{ chapter.homeworkDesc }}</text>
						</view>
					</view>
				</view>
			</view>

			<!-- 学习周期信息 -->
			<view class="cycle-section">
				<view class="cycle-item">
					<text class="cycle-icon">📅</text>
					<text class="cycle-label">学习周期</text>
					<text class="cycle-value">30天</text>
				</view>
				<view class="cycle-item">
					<text class="cycle-icon">🏆</text>
					<text class="cycle-label">实战项目</text>
					<text class="cycle-value">3个</text>
				</view>
				<view class="cycle-item">
					<text class="cycle-icon">💪</text>
					<text class="cycle-label">作业安排</text>
					<text class="cycle-value">每章1次</text>
				</view>
			</view>

			<!-- 底部 CTA -->
			<view class="syllabus-cta">
				<button class="cta-btn" @tap="goToBuy">立即报名</button>
			</view>

			<view class="bottom-safe"></view>
		</template>
	</view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getCourseConfig, getSyllabus } from '@/api/order'
import { track } from '@/api/action'
import { formatPrice } from '@/utils/format'
import Loading from '@/components/Loading.vue'

const loading = ref(true)
const syllabus = ref([])
const courseInfo = ref(null)
const expandedIndex = ref(-1)

onMounted(async () => {
	try {
		const [syllabusData, configData] = await Promise.all([
			getSyllabus().catch(() => []),
			getCourseConfig().catch(() => null)
		])
		syllabus.value = Array.isArray(syllabusData) ? syllabusData : []
		courseInfo.value = configData
	} catch (e) {
		console.error('加载大纲失败:', e)
		uni.showToast({ title: '加载失败', icon: 'none' })
	} finally {
		loading.value = false
	}
})

function padNum(n) {
	return n < 10 ? '0' + n : '' + n
}

function toggleChapter(idx) {
	expandedIndex.value = expandedIndex.value === idx ? -1 : idx
	track('click_syllabus', {
		value: String(idx + 1),
		extra: { chapterName: syllabus.value[idx]?.chapterName }
	})
}

function goToBuy() {
	track('click_signup', { page: '/pages/course/syllabus', extra: { action: 'go_buy' } })
	track('click_buy', { page: '/pages/course/syllabus' })
	uni.navigateTo({ url: '/pages/buy/index' })
}
</script>

<style lang="scss" scoped>
.syllabus-page {
	min-height: 100vh;
	background: #f5f6fa;
	padding-bottom: 120rpx;
}

.course-header {
	background: linear-gradient(135deg, #1a1a2e, #0f3460);
	padding: 48rpx 32rpx;
	text-align: center;
}

.course-name {
	font-size: 38rpx;
	font-weight: 700;
	color: #fff;
	display: block;
	margin-bottom: 12rpx;
}

.course-price {
	display: flex;
	align-items: center;
	justify-content: center;
	gap: 12rpx;
}

.price-current {
	font-size: 44rpx;
	font-weight: 800;
	color: #ff4d4f;
}

.price-original {
	font-size: 26rpx;
	color: rgba(255, 255, 255, 0.5);
	text-decoration: line-through;
}

.syllabus-stats {
	padding: 24rpx 32rpx;
	display: flex;
	justify-content: space-between;
	align-items: center;
}

.stats-text {
	font-size: 24rpx;
	color: #999;
}

.stats-dots {
	display: flex;
	gap: 6rpx;
}

.stat-dot {
	width: 12rpx;
	height: 12rpx;
	border-radius: 50%;
	background: #e0e0e0;

	&.active {
		background: #4A90D9;
		width: 20rpx;
		border-radius: 6rpx;
	}
}

.syllabus-list {
	padding: 0 32rpx;
}

.chapter-card {
	background: #fff;
	border-radius: 16rpx;
	margin-bottom: 16rpx;
	overflow: hidden;
	box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
	transition: all 0.3s;

	&.expanded {
		box-shadow: 0 4rpx 20rpx rgba(74, 144, 217, 0.12);
	}
}

.chapter-header {
	display: flex;
	align-items: center;
	padding: 24rpx;
	gap: 16rpx;
}

.chapter-number {
	width: 48rpx;
	height: 48rpx;
	background: linear-gradient(135deg, #4A90D9, #357ABD);
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
}

.chapter-num-text {
	font-size: 20rpx;
	font-weight: 700;
	color: #fff;
}

.chapter-info {
	flex: 1;
}

.chapter-name {
	font-size: 28rpx;
	font-weight: 600;
	color: #1a1a2e;
	display: block;
	margin-bottom: 4rpx;
}

.chapter-meta {
	display: flex;
	gap: 12rpx;
}

.chapter-lessons, .chapter-duration {
	font-size: 22rpx;
	color: #999;
}

.chapter-arrow {
	transition: transform 0.3s;
	&.open {
		transform: rotate(180deg);
	}
}

.arrow-icon {
	font-size: 24rpx;
	color: #ccc;
}

.chapter-content {
	padding: 0 24rpx 24rpx;
}

.lesson-item {
	display: flex;
	align-items: flex-start;
	gap: 12rpx;
	padding: 16rpx 0;
	border-top: 1rpx solid #f5f5f5;
}

.lesson-bullet {
	width: 12rpx;
	height: 12rpx;
	border: 2rpx solid #4A90D9;
	border-radius: 50%;
	margin-top: 8rpx;
	flex-shrink: 0;
}

.lesson-info {
	flex: 1;
}

.lesson-title {
	font-size: 26rpx;
	color: #333;
	display: block;
	margin-bottom: 4rpx;
}

.lesson-summary {
	font-size: 22rpx;
	color: #999;
}

.chapter-homework {
	margin-top: 12rpx;
	padding: 16rpx;
	background: #fff8e1;
	border-radius: 12rpx;
	display: flex;
	align-items: center;
	gap: 8rpx;
}

.homework-icon {
	font-size: 24rpx;
}

.homework-text {
	font-size: 22rpx;
	color: #b8860b;
}

.syllabus-cta {
	padding: 32rpx 32rpx;
}

.cta-btn {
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
}

.bottom-safe {
	height: 40rpx;
}
</style>
