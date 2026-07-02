<template>
	<view class="loading-container" :class="[type, { fullscreen: fullscreen }]">
		<view class="loading-spinner" v-if="!customIcon">
			<view class="spinner-circle" v-for="i in 12" :key="i" :style="circleStyle(i)"></view>
		</view>
		<image class="loading-icon" :src="customIcon" mode="aspectFit" v-else></image>
		<text class="loading-text" v-if="text">{{ text }}</text>
		<slot />
	</view>
</template>

<script setup>
const props = defineProps({
	type: { type: String, default: 'default' },
	text: { type: String, default: '' },
	fullscreen: { type: Boolean, default: false },
	customIcon: { type: String, default: '' }
})

function circleStyle(i) {
	const size = 6
	const radius = 18
	const angle = (i * 30) - 90
	const rad = (angle * Math.PI) / 180
	const x = radius + radius * Math.cos(rad) - size / 2
	const y = radius + radius * Math.sin(rad) - size / 2
	const opacity = 0.1 + (i / 12) * 0.9
	return {
		width: size + 'rpx',
		height: size + 'rpx',
		left: x + 'rpx',
		top: y + 'rpx',
		opacity,
		animationDelay: (i * 0.1) + 's'
	}
}
</script>

<style lang="scss" scoped>
.loading-container {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 48rpx 0;

	&.fullscreen {
		position: fixed;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background: rgba(255, 255, 255, 0.95);
		z-index: 999;
		padding: 0;
	}

	&.overlay {
		position: absolute;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background: rgba(255, 255, 255, 0.8);
		z-index: 100;
	}
}

.loading-spinner {
	position: relative;
	width: 40rpx;
	height: 40rpx;
}

.spinner-circle {
	position: absolute;
	border-radius: 50%;
	background: #4A90D9;
	animation: spin-fade 1.2s linear infinite;
}

@keyframes spin-fade {
	0%, 100% { opacity: 1; }
	50% { opacity: 0.3; }
}

.loading-icon {
	width: 80rpx;
	height: 80rpx;
}

.loading-text {
	font-size: 24rpx;
	color: #999;
	margin-top: 16rpx;
}
</style>
