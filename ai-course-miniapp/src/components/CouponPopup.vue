<template>
	<view>
		<!-- 遮罩层 -->
		<view class="popup-overlay" :class="{ active: visible }" @tap="handleClose">
			<!-- 弹窗内容 -->
			<view class="popup-content" :class="{ active: visible }" @tap.stop>
				<!-- 关闭按钮 -->
				<view class="close-btn" @tap="handleClose">
					<text class="close-icon">✕</text>
				</view>

				<!-- 标题区域 -->
				<view class="popup-header">
					<image class="header-icon" src="/static/coupon-bg.png" mode="aspectFit" v-if="type === 'coupon'"></image>
					<text class="header-title">{{ title }}</text>
					<text class="header-subtitle">{{ subtitle }}</text>
				</view>

				<!-- 优惠券信息 -->
				<view class="coupon-info" v-if="type === 'coupon' && coupon">
					<view class="coupon-value-row">
						<text class="coupon-symbol" v-if="coupon.type === 'fixed'">¥</text>
						<text class="coupon-value">
							{{ coupon.type === 'fixed' ? coupon.value : (coupon.value * 100) + '%' }}
						</text>
						<text class="coupon-label" v-if="coupon.type === 'percent'">OFF</text>
					</view>
					<text class="coupon-name">{{ coupon.name }}</text>
					<text class="coupon-desc" v-if="coupon.description">{{ coupon.description }}</text>
					<view class="coupon-time" v-if="coupon.endTime">
						<text class="time-label">有效期至：</text>
						<text class="time-value">{{ coupon.endTime }}</text>
					</view>
				</view>

				<!-- 联系留资区域 -->
				<view class="contact-section" v-if="showContact">
					<text class="contact-title">留下联系方式，获取专属服务</text>
					<input
						class="contact-input"
						type="number"
						placeholder="* 请输入手机号"
						v-model="phone"
						maxlength="11"
					/>
					<input
						class="contact-input"
						type="text"
						placeholder="微信号（选填）"
						v-model="wechatId"
					/>
					<!-- 学习目标（需求说明书 lead_contact.learning_goal） -->
					<text class="goal-label">学习目标（选填）</text>
					<view class="goal-tags">
						<view
							class="goal-tag"
							v-for="goal in goalOptions"
							:key="goal"
							:class="{ active: learningGoal === goal }"
							@tap="learningGoal = learningGoal === goal ? '' : goal"
						>
							<text>{{ goal }}</text>
						</view>
					</view>
				</view>

				<!-- 操作按钮 -->
				<view class="action-btn" :class="{ claimed: claimed }" @tap="handleAction">
					<text>{{ claimed ? '已领取' : actionText }}</text>
				</view>

				<!-- 提示 -->
				<text class="popup-tip" v-if="tip">{{ tip }}</text>
			</view>
		</view>
	</view>
</template>

<script setup>
import { ref } from 'vue'
import { claimCoupon } from '@/api/coupon'
import { submitContact } from '@/api/contact'
import { track } from '@/api/action'

const props = defineProps({
	/** 是否显示 */
	visible: { type: Boolean, default: false },
	/** 弹窗类型 coupon-优惠券 contact-联系 */
	type: { type: String, default: 'coupon' },
	/** 标题 */
	title: { type: String, default: '恭喜你获得专属优惠！' },
	/** 副标题 */
	subtitle: { type: String, default: '' },
	/** 按钮文案 */
	actionText: { type: String, default: '立即领取' },
	/** 提示文案 */
	tip: { type: String, default: '' },
	/** 优惠券数据 */
	coupon: { type: Object, default: null },
	/** 是否显示留资区域 */
	showContact: { type: Boolean, default: false }
})

const emit = defineEmits(['close', 'claim', 'contact'])

const claimed = ref(false)
const phone = ref('')
const wechatId = ref('')
const learningGoal = ref('')
const goalOptions = ['转行求职', '工作提效', '兴趣探索', '备考证书']

function getCurrentPage() {
	const pages = getCurrentPages()
	if (pages.length > 0) {
		return '/' + pages[pages.length - 1].route
	}
	return ''
}

function handleClose() {
	emit('close')
}

async function handleAction() {
	if (claimed.value) return

	if (props.type === 'coupon' && props.coupon) {
		// 手机号选填，填了才提交留资
		try {
			const res = await claimCoupon(props.coupon.id)
			claimed.value = true
			track('claim_coupon', { value: String(props.coupon.id) })
			emit('claim', res)

			uni.showToast({ title: '领取成功！', icon: 'success' })

			// 如果有留资区域，提交用户联系方式到 lead_contact 表（手机号选填）
			if (props.showContact && (phone.value || wechatId.value)) {
				try {
					await submitContact({
						phone: phone.value,
						wechatId: wechatId.value,
						learningGoal: learningGoal.value,
						page: getCurrentPage()
					})
				} catch (_) {}
				emit('contact', {
					phone: phone.value,
					wechatId: wechatId.value,
					learningGoal: learningGoal.value
				})
			}
		} catch (e) {
			uni.showToast({ title: e.message || '领取失败', icon: 'none' })
		}
	}
}
</script>

<style lang="scss" scoped>
.popup-overlay {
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

.popup-content {
	width: 580rpx;
	background: #fff;
	border-radius: 24rpx;
	padding: 40rpx 36rpx 36rpx;
	position: relative;
	transform: scale(0.85);
	transition: transform 0.3s ease;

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

.popup-header {
	text-align: center;
	margin-bottom: 28rpx;
}

.header-icon {
	width: 120rpx;
	height: 120rpx;
	margin-bottom: 16rpx;
}

.header-title {
	font-size: 36rpx;
	font-weight: 700;
	color: #1a1a2e;
	display: block;
}

.header-subtitle {
	font-size: 24rpx;
	color: #999;
	margin-top: 8rpx;
	display: block;
}

.coupon-info {
	text-align: center;
	margin-bottom: 28rpx;
	padding: 24rpx;
	background: linear-gradient(135deg, #fff5f5, #fff0e6);
	border-radius: 16rpx;
	border: 1px dashed #f5222d;
}

.coupon-value-row {
	display: flex;
	align-items: baseline;
	justify-content: center;
	gap: 4rpx;
	margin-bottom: 12rpx;
}

.coupon-symbol {
	font-size: 36rpx;
	font-weight: 700;
	color: #f5222d;
}

.coupon-value {
	font-size: 72rpx;
	font-weight: 800;
	color: #f5222d;
	line-height: 1;
}

.coupon-label {
	font-size: 28rpx;
	font-weight: 700;
	color: #f5222d;
}

.coupon-name {
	font-size: 28rpx;
	font-weight: 600;
	color: #333;
	display: block;
	margin-bottom: 8rpx;
}

.coupon-desc {
	font-size: 22rpx;
	color: #666;
	display: block;
	margin-bottom: 8rpx;
}

.coupon-time {
	display: flex;
	align-items: center;
	justify-content: center;
	gap: 4rpx;
}

.time-label, .time-value {
	font-size: 20rpx;
	color: #999;
}

.contact-section {
	margin-bottom: 24rpx;
}

.contact-title {
	font-size: 24rpx;
	color: #666;
	display: block;
	margin-bottom: 16rpx;
	text-align: center;
}

.contact-input {
	width: 100%;
	height: 72rpx;
	border: 1px solid #eee;
	border-radius: 12rpx;
	padding: 0 20rpx;
	font-size: 26rpx;
	margin-bottom: 16rpx;
	box-sizing: border-box;
}

/* === 学习目标标签 === */
.goal-label {
	font-size: 22rpx;
	color: #999;
	display: block;
	margin-bottom: 12rpx;
}

.goal-tags {
	display: flex;
	flex-wrap: wrap;
	gap: 12rpx;
	margin-bottom: 8rpx;
}

.goal-tag {
	padding: 10rpx 24rpx;
	border: 2rpx solid #e0e0e0;
	border-radius: 32rpx;
	font-size: 22rpx;
	color: #666;
	background: #fafafa;
	transition: all 0.2s;

	&.active {
		border-color: #f5222d;
		background: #fff5f5;
		color: #f5222d;
	}

	&:active {
		opacity: 0.8;
	}
}

.action-btn {
	height: 88rpx;
	background: linear-gradient(135deg, #f5222d, #ff4d4f);
	border-radius: 44rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 32rpx;
	font-weight: 600;
	color: #fff;
	box-shadow: 0 8rpx 24rpx rgba(245, 34, 45, 0.3);

	&:active {
		opacity: 0.9;
		transform: scale(0.98);
	}

	&.claimed {
		background: #ccc;
		box-shadow: none;
	}
}

.popup-tip {
	font-size: 20rpx;
	color: #bbb;
	text-align: center;
	display: block;
	margin-top: 16rpx;
}
</style>
