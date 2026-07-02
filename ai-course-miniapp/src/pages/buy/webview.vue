<template>
	<view class="webview-page">
		<!-- 加载中提示 -->
		<view class="loading-bar" v-if="pageLoading">
			<text class="loading-text">页面加载中...</text>
		</view>

		<!-- #ifdef MP-WEIXIN -->
		<!-- 微信小程序使用 web-view 组件打开外部链接 -->
		<web-view
			v-if="targetUrl"
			:src="targetUrl"
			@load="onLoad"
			@error="onError"
		></web-view>
		<!-- #endif -->

		<!-- #ifndef MP-WEIXIN -->
		<!-- 非微信小程序环境：提示复制链接 -->
		<view class="fallback-section" v-if="targetUrl">
			<view class="fallback-card">
				<text class="fallback-icon">🔗</text>
				<text class="fallback-title">前往购买</text>
				<text class="fallback-desc">请复制链接，在浏览器中打开完成购买</text>
				<view class="url-box">
					<text class="url-text" selectable>{{ targetUrl }}</text>
				</view>
				<button class="copy-btn" @tap="copyUrl">复制链接</button>
			</view>
		</view>
		<!-- #endif -->

		<!-- URL 缺失时的错误提示 -->
		<view class="error-section" v-if="!targetUrl">
			<text class="error-text">购买链接不存在，请返回重试</text>
			<button class="back-btn" @tap="goBack">返回</button>
		</view>
	</view>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const targetUrl = ref('')
const pageLoading = ref(true)

onMounted(() => {
	// 从 Storage 读取由 buy/index.vue 写入的跳转 URL
	const url = uni.getStorageSync('pendingBuyUrl')
	if (url) {
		targetUrl.value = url
		// 使用后立即清除，防止下次误读
		uni.removeStorageSync('pendingBuyUrl')
	}
	pageLoading.value = false
})

function onLoad() {
	pageLoading.value = false
}

function onError() {
	pageLoading.value = false
	uni.showToast({ title: '页面加载失败，请重试', icon: 'none' })
}

function copyUrl() {
	uni.setClipboardData({
		data: targetUrl.value,
		success: () => {
			uni.showToast({ title: '链接已复制', icon: 'success' })
		}
	})
}

function goBack() {
	uni.navigateBack()
}
</script>

<style lang="scss" scoped>
.webview-page {
	width: 100%;
	height: 100vh;
	position: relative;
}

/* web-view 组件需要占满整个容器 */
web-view {
	width: 100%;
	height: 100%;
}

.loading-bar {
	position: absolute;
	top: 0;
	left: 0;
	right: 0;
	height: 80rpx;
	background: rgba(0, 0, 0, 0.6);
	display: flex;
	align-items: center;
	justify-content: center;
	z-index: 10;
}

.loading-text {
	font-size: 26rpx;
	color: #fff;
}

/* 非小程序降级 UI */
.fallback-section {
	display: flex;
	align-items: center;
	justify-content: center;
	min-height: 100vh;
	padding: 40rpx;
	background: #f5f6fa;
}

.fallback-card {
	background: #fff;
	border-radius: 24rpx;
	padding: 60rpx 40rpx;
	text-align: center;
	box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.06);
	width: 100%;
}

.fallback-icon {
	font-size: 80rpx;
	display: block;
	margin-bottom: 24rpx;
}

.fallback-title {
	font-size: 36rpx;
	font-weight: 700;
	color: #1a1a2e;
	display: block;
	margin-bottom: 12rpx;
}

.fallback-desc {
	font-size: 26rpx;
	color: #999;
	display: block;
	margin-bottom: 32rpx;
}

.url-box {
	background: #f5f6fa;
	border-radius: 12rpx;
	padding: 20rpx;
	margin-bottom: 32rpx;
	word-break: break-all;
}

.url-text {
	font-size: 22rpx;
	color: #4A90D9;
	line-height: 1.6;
}

.copy-btn {
	width: 100%;
	height: 80rpx;
	background: linear-gradient(135deg, #4A90D9, #357ABD);
	color: #fff;
	font-size: 30rpx;
	font-weight: 600;
	border-radius: 40rpx;
	display: flex;
	align-items: center;
	justify-content: center;
}

/* 错误提示 */
.error-section {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	min-height: 100vh;
	gap: 32rpx;
}

.error-text {
	font-size: 28rpx;
	color: #999;
}

.back-btn {
	height: 72rpx;
	padding: 0 48rpx;
	background: #4A90D9;
	color: #fff;
	font-size: 28rpx;
	border-radius: 36rpx;
	display: flex;
	align-items: center;
	justify-content: center;
}
</style>
