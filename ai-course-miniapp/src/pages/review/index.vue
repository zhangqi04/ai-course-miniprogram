<template>
	<view class="review-page">
		<Loading v-if="loading" text="加载学员反馈..." />

		<template v-else>
			<!-- 评分概览 -->
			<view class="review-summary">
				<view class="summary-stats">
					<text class="summary-score">{{ avgRating }}</text>
					<StarRating :rating="Math.round(avgRating)" :size="24" :disabled="true" />
					<text class="summary-count">{{ reviews.length }} 条评价</text>
				</view>
			</view>

			<!-- 反馈列表 -->
			<view class="review-list">
				<view
					class="review-card fade-in"
					v-for="(item, idx) in reviews"
					:key="item.id"
					:style="{ animationDelay: idx * 0.08 + 's' }"
				>
					<view class="review-header">
						<image
							class="review-avatar"
							:src="item.avatar || '/static/default-avatar.png'"
							mode="aspectFill"
						></image>
						<view class="review-user">
							<text class="review-name">{{ item.studentName }}</text>
							<StarRating :rating="item.rating" :size="18" :disabled="true" />
						</view>
						<text class="review-time" v-if="item.createdAt">{{ formatDate(item.createdAt, 'MM/DD') }}</text>
					</view>

					<text class="review-content">{{ item.content }}</text>

					<!-- 就业信息 -->
					<view class="employment-info" v-if="item.employmentInfo">
						<text class="employment-icon">💼</text>
						<text class="employment-text">{{ item.employmentInfo }}</text>
					</view>

					<!-- 项目成果 -->
					<view class="section-label" v-if="item.projectImageUrls && item.projectImageUrls.length > 0">
						<text class="section-label-text">📁 项目成果</text>
					</view>
					<scroll-view
						class="review-images"
						scroll-x
						show-scrollbar="false"
						v-if="item.projectImageUrls && item.projectImageUrls.length > 0"
					>
						<image
							v-for="(img, iidx) in item.projectImageUrls"
							:key="iidx"
							class="review-image"
							:src="img"
							mode="aspectFill"
						></image>
					</scroll-view>

					<!-- 作品案例 -->
					<view class="section-label" v-if="item.workCaseUrls && item.workCaseUrls.length > 0">
						<text class="section-label-text">🏆 作品案例</text>
					</view>
					<scroll-view
						class="review-images"
						scroll-x
						show-scrollbar="false"
						v-if="item.workCaseUrls && item.workCaseUrls.length > 0"
					>
						<image
							v-for="(img, widx) in item.workCaseUrls"
							:key="'w'+widx"
							class="review-image"
							:src="img"
							mode="aspectFill"
							@tap="previewImage(item.workCaseUrls, widx)"
						></image>
					</scroll-view>

					<!-- 标签 -->
					<view class="review-tags" v-if="item.tags && item.tags.length > 0">
						<text class="review-tag" v-for="tag in item.tags" :key="tag">{{ tag }}</text>
					</view>
				</view>

				<!-- 空状态 -->
				<view class="empty-state" v-if="reviews.length === 0 && !loading">
					<text class="empty-icon">💬</text>
					<text>暂无学员反馈</text>
				</view>
			</view>

			<view class="bottom-safe"></view>
		</template>
	</view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getReviews } from '@/api/order'
import { track } from '@/api/action'
import { formatDate } from '@/utils/format'
import Loading from '@/components/Loading.vue'
import StarRating from '@/components/StarRating.vue'

const loading = ref(true)
const reviews = ref([])

const avgRating = computed(() => {
	if (reviews.value.length === 0) return '0.0'
	const total = reviews.value.reduce((sum, r) => sum + r.rating, 0)
	return (total / reviews.value.length).toFixed(1)
})

onMounted(async () => {
	track('view_review')
	try {
		const data = await getReviews()
		reviews.value = Array.isArray(data) ? data : []
	} catch (e) {
		console.error('加载反馈失败:', e)
		uni.showToast({ title: '加载失败', icon: 'none' })
	} finally {
		loading.value = false
	}
})

function previewImage(urls, index) {
	uni.previewImage({
		urls: urls,
		current: urls[index] || urls[0]
	})
}
</script>

<style lang="scss" scoped>
.review-page {
	min-height: 100vh;
	background: #f5f6fa;
}

.review-summary {
	background: linear-gradient(135deg, #4A90D9, #357ABD);
	padding: 48rpx 32rpx;
	text-align: center;
}

.summary-stats {
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 12rpx;
}

.summary-score {
	font-size: 72rpx;
	font-weight: 800;
	color: #fff;
	line-height: 1;
}

.summary-count {
	font-size: 24rpx;
	color: rgba(255, 255, 255, 0.8);
}

.review-list {
	padding: 0 32rpx;
	margin-top: 16rpx;
}

.review-card {
	background: #fff;
	border-radius: 20rpx;
	padding: 32rpx;
	margin-bottom: 20rpx;
	box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.04);
	animation: fadeIn 0.3s ease-out backwards;
}

.review-header {
	display: flex;
	align-items: center;
	gap: 16rpx;
	margin-bottom: 16rpx;
}

.review-avatar {
	width: 64rpx;
	height: 64rpx;
	border-radius: 50%;
	flex-shrink: 0;
}

.review-user {
	flex: 1;
	display: flex;
	flex-direction: column;
	gap: 4rpx;
}

.review-name {
	font-size: 28rpx;
	font-weight: 500;
	color: #1a1a2e;
}

.review-time {
	font-size: 20rpx;
	color: #ccc;
}

.review-content {
	font-size: 26rpx;
	color: #333;
	line-height: 1.7;
}

/* === 就业信息 === */
.employment-info {
	margin-top: 16rpx;
	padding: 16rpx 20rpx;
	background: linear-gradient(135deg, #edf7ed, #e8f5e9);
	border-radius: 12rpx;
	display: flex;
	align-items: center;
	gap: 10rpx;
}

.employment-icon {
	font-size: 24rpx;
}

.employment-text {
	font-size: 24rpx;
	color: #2e7d32;
	font-weight: 500;
}

/* === 小节标签 === */
.section-label {
	margin-top: 16rpx;
	margin-bottom: 8rpx;
}

.section-label-text {
	font-size: 22rpx;
	color: #666;
	font-weight: 500;
}

.review-images {
	display: flex;
	gap: 12rpx;
	margin-top: 8rpx;
	white-space: nowrap;
}

.review-image {
	width: 200rpx;
	height: 200rpx;
	border-radius: 12rpx;
	margin-right: 12rpx;
}

.review-tags {
	display: flex;
	flex-wrap: wrap;
	gap: 8rpx;
	margin-top: 16rpx;
}

.review-tag {
	padding: 6rpx 18rpx;
	background: linear-gradient(135deg, #e8f4fd, #f0e6ff);
	color: #4A90D9;
	font-size: 20rpx;
	border-radius: 20rpx;
}

.bottom-safe {
	height: 40rpx;
}

@keyframes fadeIn {
	from { opacity: 0; transform: translateY(20rpx); }
	to { opacity: 1; transform: translateY(0); }
}
</style>
