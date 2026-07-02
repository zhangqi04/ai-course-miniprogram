<template>
	<view>
		<!-- 遮罩层 -->
		<view class="qrcode-overlay" :class="{ active: visible }" @tap="handleClose">
			<view class="qrcode-content" :class="{ active: visible }" @tap.stop>
				<!-- 关闭按钮 -->
				<view class="close-btn" @tap="handleClose">
					<text class="close-icon">✕</text>
				</view>

				<text class="qrcode-title">扫码添加老师</text>
				<text class="qrcode-desc">获取更多课程资讯和专属优惠</text>

				<!-- 二维码列表 -->
				<view class="qrcode-list" v-if="qrcodes.length > 0">
					<view class="qrcode-item" v-for="item in qrcodes" :key="item.id">
						<image class="qrcode-img" :src="item.imageUrl" mode="aspectFit"></image>
						<text class="qrcode-name">{{ item.name }}</text>
					</view>
				</view>

				<!-- 加载状态 -->
				<Loading v-if="loading" text="加载二维码..." />

				<!-- 空状态 -->
				<view class="empty-state" v-if="!loading && qrcodes.length === 0">
					<text class="empty-icon">📱</text>
					<text>暂无二维码信息</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
import { ref, watch } from 'vue'
import { getQRCodes } from '@/api/order'
import { track } from '@/api/action'
import Loading from '@/components/Loading.vue'

const props = defineProps({
	visible: { type: Boolean, default: false }
})

const emit = defineEmits(['close'])

const qrcodes = ref([])
const loading = ref(false)

watch(() => props.visible, async (val) => {
	if (val && qrcodes.value.length === 0) {
		await loadQRCodes()
	}
})

async function loadQRCodes() {
	loading.value = true
	try {
		const data = await getQRCodes()
		qrcodes.value = Array.isArray(data) ? data : []
	} catch (e) {
		console.error('加载二维码失败:', e)
	} finally {
		loading.value = false
	}
}

function handleClose() {
	track('click_wechat', { page: 'qrcode_popup' })
	emit('close')
}
</script>

<style lang="scss" scoped>
.qrcode-overlay {
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background: rgba(0, 0, 0, 0.5);
	z-index: 999;
	display: flex;
	align-items: center;
	justify-content: center;
	opacity: 0;
	pointer-events: none;
	transition: opacity 0.3s ease;

	&.active {
		opacity: 1;
		pointer-events: auto;
	}
}

.qrcode-content {
	width: 580rpx;
	background: #fff;
	border-radius: 24rpx;
	padding: 40rpx 36rpx 36rpx;
	position: relative;
	transform: scale(0.85);
	transition: transform 0.3s ease;
	max-height: 80vh;
	overflow-y: auto;

	&.active {
		transform: scale(1);
	}
}

.close-btn {
	position: absolute;
	top: 16rpx;
	right: 16rpx;
	width: 48rpx;
	height: 48rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	z-index: 1;
}

.close-icon {
	font-size: 32rpx;
	color: #ccc;
}

.qrcode-title {
	font-size: 34rpx;
	font-weight: 700;
	color: #1a1a2e;
	display: block;
	text-align: center;
	margin-bottom: 8rpx;
}

.qrcode-desc {
	font-size: 24rpx;
	color: #999;
	display: block;
	text-align: center;
	margin-bottom: 28rpx;
}

.qrcode-list {
	display: flex;
	flex-direction: column;
	gap: 24rpx;
}

.qrcode-item {
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 12rpx;
}

.qrcode-img {
	width: 300rpx;
	height: 300rpx;
	border-radius: 12rpx;
	background: #f5f6fa;
}

.qrcode-name {
	font-size: 26rpx;
	color: #333;
	font-weight: 500;
}

.empty-state {
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 12rpx;
	padding: 40rpx 0;
	color: #999;
	font-size: 24rpx;
}

.empty-icon {
	font-size: 64rpx;
}
</style>
