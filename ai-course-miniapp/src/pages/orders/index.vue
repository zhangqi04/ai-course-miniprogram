<template>
	<view class="orders-page">
		<Loading v-if="loading" text="加载订单..." />

		<template v-else>
			<!-- 订单统计 -->
			<view class="stats-section" v-if="orders.length > 0">
				<text class="stats-text">共 {{ total }} 笔订单</text>
			</view>

			<!-- 订单列表 -->
			<view class="order-list">
				<view
					class="order-card fade-in"
					v-for="(item, idx) in orders"
					:key="item.id"
					:style="{ animationDelay: idx * 0.08 + 's' }"
				>
					<view class="order-header">
						<text class="order-course">{{ item.courseName }}</text>
						<text class="order-status" :class="statusClass(item.status)">{{ statusText(item.status) }}</text>
					</view>
					<view class="order-body">
						<view class="order-price-row">
							<text class="price-label">课程价格</text>
							<text class="price-value">¥{{ formatPrice(item.originalPrice) }}</text>
						</view>
						<view class="order-price-row" v-if="item.discountAmount > 0">
							<text class="price-label price-discount-label">优惠减免</text>
							<text class="price-value price-discount">-¥{{ formatPrice(item.discountAmount) }}</text>
						</view>
						<view class="order-price-row order-total">
							<text class="price-label">实付</text>
							<text class="price-value price-total">¥{{ formatPrice(item.finalPrice) }}</text>
						</view>
					</view>
					<view class="order-footer">
						<text class="order-time">{{ formatDate(item.createdAt, 'YYYY/MM/DD HH:mm') }}</text>
						<text class="order-no" v-if="item.orderNo">订单号: {{ item.orderNo }}</text>
					</view>
				</view>
			</view>

			<!-- 空状态 -->
			<view class="empty-state" v-if="orders.length === 0 && !loading">
				<text class="empty-icon">📦</text>
				<text>暂无订单记录</text>
				<button class="btn-buy" @tap="goToBuy">去报名课程</button>
			</view>

			<!-- 加载更多 -->
			<view class="load-more" v-if="hasMore">
				<Loading text="加载更多..." />
			</view>

			<view class="bottom-safe"></view>
		</template>
	</view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMyOrders } from '@/api/order'
import { formatPrice, formatDate } from '@/utils/format'
import Loading from '@/components/Loading.vue'

const loading = ref(true)
const orders = ref([])
const page = ref(1)
const total = ref(0)
const hasMore = ref(false)
const PAGE_SIZE = 10

onMounted(async () => {
	await loadOrders()
})

async function loadOrders() {
	try {
		loading.value = true
		const res = await getMyOrders(page.value, PAGE_SIZE)
		const records = res.records || []
		total.value = res.total || 0
		hasMore.value = records.length >= PAGE_SIZE

		if (page.value === 1) {
			orders.value = records
		} else {
			orders.value = [...orders.value, ...records]
		}
	} catch (e) {
		console.error('加载订单失败:', e)
		uni.showToast({ title: '加载失败', icon: 'none' })
	} finally {
		loading.value = false
	}
}

function statusClass(status) {
	const map = { 0: 'pending', 1: 'completed', 2: 'cancelled' }
	return map[status] || ''
}

function statusText(status) {
	const map = { 0: '待处理', 1: '已跳转', 2: '已取消' }
	return map[status] || '未知'
}

function goToBuy() {
	uni.navigateTo({ url: '/pages/buy/index' })
}
</script>

<style lang="scss" scoped>
.orders-page {
	min-height: 100vh;
	background: #f5f6fa;
}

.stats-section {
	padding: 24rpx 32rpx 0;
}

.stats-text {
	font-size: 24rpx;
	color: #999;
}

.order-list {
	padding: 16rpx 32rpx;
}

.order-card {
	background: #fff;
	border-radius: 20rpx;
	padding: 28rpx;
	margin-bottom: 20rpx;
	box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.04);
	animation: fadeIn 0.3s ease-out backwards;
}

.order-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 16rpx;
}

.order-course {
	font-size: 28rpx;
	font-weight: 600;
	color: #1a1a2e;
}

.order-status {
	font-size: 22rpx;
	font-weight: 500;
	padding: 4rpx 16rpx;
	border-radius: 20rpx;

	&.pending {
		color: #fa8c16;
		background: #fff7e6;
	}
	&.completed {
		color: #52c41a;
		background: #f6ffed;
	}
	&.cancelled {
		color: #999;
		background: #f5f5f5;
	}
}

.order-body {
	border-top: 1rpx solid #f5f5f5;
	padding-top: 12rpx;
}

.order-price-row {
	display: flex;
	justify-content: space-between;
	padding: 6rpx 0;
}

.price-label {
	font-size: 24rpx;
	color: #999;
}

.price-value {
	font-size: 24rpx;
	color: #333;
}

.price-discount-label {
	color: #52c41a;
}

.price-discount {
	color: #52c41a;
}

.order-total {
	border-top: 1rpx solid #f5f5f5;
	margin-top: 6rpx;
	padding-top: 12rpx;
}

.price-total {
	font-size: 28rpx;
	font-weight: 700;
	color: #f5222d;
}

.order-footer {
	display: flex;
	justify-content: space-between;
	margin-top: 12rpx;
	padding-top: 12rpx;
	border-top: 1rpx solid #f5f5f5;
}

.order-time {
	font-size: 20rpx;
	color: #bbb;
}

.order-no {
	font-size: 20rpx;
	color: #ccc;
}

.empty-state {
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 16rpx;
	padding: 120rpx 32rpx;
	color: #999;
	font-size: 26rpx;
}

.empty-icon {
	font-size: 80rpx;
}

.btn-buy {
	width: 240rpx;
	height: 72rpx;
	background: linear-gradient(135deg, #f5222d, #ff4d4f);
	color: #fff;
	font-size: 26rpx;
	font-weight: 600;
	border-radius: 36rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	margin-top: 16rpx;
}

.load-more {
	padding: 24rpx 0;
}

.bottom-safe {
	height: 40rpx;
}

@keyframes fadeIn {
	from { opacity: 0; transform: translateY(20rpx); }
	to { opacity: 1; transform: translateY(0); }
}
</style>
