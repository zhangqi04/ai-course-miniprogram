<template>
	<view class="countdown-timer">
		<text class="label" v-if="label">{{ label }}</text>
		<view class="time-blocks">
			<view class="time-block" v-if="showDays">
				<text class="time-num">{{ displayDays }}</text>
				<text class="time-unit">天</text>
			</view>
			<text class="time-sep" v-if="showDays">:</text>
			<view class="time-block">
				<text class="time-num">{{ displayHours }}</text>
				<text class="time-unit">时</text>
			</view>
			<text class="time-sep">:</text>
			<view class="time-block">
				<text class="time-num">{{ displayMinutes }}</text>
				<text class="time-unit">分</text>
			</view>
			<text class="time-sep">:</text>
			<view class="time-block">
				<text class="time-num">{{ displaySeconds }}</text>
				<text class="time-unit">秒</text>
			</view>
		</view>
	</view>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'

const props = defineProps({
	/** 目标时间（ISO 日期字符串或时间戳） */
	targetTime: { type: [String, Number], default: '' },
	/** 倒计时秒数（与 targetTime 二选一） */
	seconds: { type: Number, default: 0 },
	/** 标签文案 */
	label: { type: String, default: '' },
	/** 是否显示天 */
	showDays: { type: Boolean, default: false },
	/** 倒计时结束文案 */
	endText: { type: String, default: '已结束' },
	/** 自定义样式 */
	customStyle: { type: Object, default: () => ({}) }
})

const emit = defineEmits(['end'])

const remainSeconds = ref(0)
let timer = null

// 计算显示的数值
const displayDays = computed(() => {
	return String(Math.floor(remainSeconds.value / 86400)).padStart(2, '0')
})
const displayHours = computed(() => {
	if (props.showDays) {
		return String(Math.floor((remainSeconds.value % 86400) / 3600)).padStart(2, '0')
	}
	return String(Math.floor(remainSeconds.value / 3600)).padStart(2, '0')
})
const displayMinutes = computed(() => {
	return String(Math.floor((remainSeconds.value % 3600) / 60)).padStart(2, '0')
})
const displaySeconds = computed(() => {
	return String(remainSeconds.value % 60).padStart(2, '0')
})

function calcRemain() {
	if (props.targetTime) {
		// iOS 不支持 "yyyy-MM-dd HH:mm:ss"，统一替换为 "yyyy/MM/dd HH:mm:ss"
		const safeTime = String(props.targetTime).replace(/-/g, '/')
		const target = new Date(safeTime).getTime()
		const now = Date.now()
		return Math.max(0, Math.floor((target - now) / 1000))
	}
	return Math.max(0, props.seconds)
}

function startTimer() {
	remainSeconds.value = calcRemain()
	if (remainSeconds.value <= 0) {
		emit('end')
		return
	}
	timer = setInterval(() => {
		remainSeconds.value--
		if (remainSeconds.value <= 0) {
			clearInterval(timer)
			timer = null
			emit('end')
		}
	}, 1000)
}

onMounted(() => {
	startTimer()
})

onUnmounted(() => {
	if (timer) {
		clearInterval(timer)
		timer = null
	}
})
</script>

<style lang="scss" scoped>
.countdown-timer {
	display: flex;
	align-items: center;
	justify-content: center;
	flex-wrap: wrap;
	gap: 8rpx;
}

.label {
	font-size: 24rpx;
	color: #666;
	margin-right: 8rpx;
}

.time-blocks {
	display: flex;
	align-items: center;
	gap: 4rpx;
}

.time-block {
	display: flex;
	flex-direction: column;
	align-items: center;
	background: linear-gradient(135deg, #2c2c2c, #1a1a2e);
	border-radius: 8rpx;
	padding: 4rpx 10rpx;
	min-width: 44rpx;
}

.time-num {
	font-size: 28rpx;
	font-weight: 700;
	color: #fff;
	font-variant-numeric: tabular-nums;
	line-height: 1.4;
}

.time-unit {
	font-size: 16rpx;
	color: rgba(255, 255, 255, 0.7);
	line-height: 1.2;
}

.time-sep {
	font-size: 28rpx;
	font-weight: 700;
	color: #333;
}
</style>
