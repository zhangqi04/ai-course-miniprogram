<template>
	<view class="user-page">
		<!-- 未登录状态 -->
		<view class="login-section" v-if="!userStore.isLoggedIn">
			<view class="login-card">
				<view class="login-avatar">
					<text class="avatar-placeholder">👤</text>
				</view>
				<text class="login-title">登录后享受完整服务</text>
				<text class="login-desc">领取优惠券、查看学习记录</text>
				<button class="login-btn" @tap="handleLogin">微信一键登录</button>
			</view>
			<view class="login-features">
				<view class="feature-item">
					<text class="feature-icon">🎫</text>
					<text class="feature-text">优惠券管理</text>
				</view>
				<view class="feature-item">
					<text class="feature-icon">📊</text>
					<text class="feature-text">学习进度</text>
				</view>
				<view class="feature-item">
					<text class="feature-icon">💬</text>
					<text class="feature-text">联系老师</text>
				</view>
			</view>
		</view>

		<!-- 已登录状态 -->
		<template v-else>
			<!-- 用户信息头 -->
			<view class="user-header">
				<image
					class="user-avatar"
					:src="userStore.avatarUrl || '/static/default-avatar.png'"
					mode="aspectFill"
				></image>
				<view class="user-info">
					<text class="user-nickname">{{ userStore.nickname }}</text>
					<text class="user-channel" v-if="userStore.userInfo?.channel">
						来源：{{ getChannelName(userStore.userInfo.channel) }}
					</text>
					<text class="user-contact" v-if="userStore.userInfo?.phone">
						📱 {{ userStore.userInfo.phone }}
					</text>
					<text class="user-contact" v-if="userStore.userInfo?.wechatId">
						💬 {{ userStore.userInfo.wechatId }}
					</text>
					<text class="user-contact-hint" v-if="!userStore.userInfo?.phone && !userStore.userInfo?.wechatId && !userStore.userInfo?.channel">
						点击「编辑」填写联系方式和来源渠道
					</text>
				</view>
				<button class="edit-btn" @tap="goToEdit">编辑</button>
			</view>

			<!-- 数据统计 -->
			<view class="stats-section">
				<view class="stat-item">
					<text class="stat-num">{{ myCouponsCount }}</text>
					<text class="stat-label">优惠券</text>
				</view>
				<view class="stat-item">
					<text class="stat-num">{{ watchCount }}</text>
					<text class="stat-label">试听次数</text>
				</view>
				<view class="stat-item">
					<text class="stat-num">{{ actionCount }}</text>
					<text class="stat-label">学习记录</text>
				</view>
			</view>

			<!-- 功能列表 -->
			<view class="menu-section">
				<view class="menu-item" @tap="goToMyCoupons">
					<text class="menu-icon">🎫</text>
					<text class="menu-text">我的优惠券</text>
					<text class="menu-arrow">›</text>
				</view>
				<view class="menu-item" @tap="goToTrialHistory">
					<text class="menu-icon">📺</text>
					<text class="menu-text">试听记录</text>
					<text class="menu-arrow">›</text>
				</view>
				<view class="menu-item" @tap="goToMaterial">
					<text class="menu-icon">📦</text>
					<text class="menu-text">领取资料</text>
					<text class="menu-arrow">›</text>
				</view>
				<view class="menu-item" @tap="goToOrders">
					<text class="menu-icon">📋</text>
					<text class="menu-text">我的订单</text>
					<text class="menu-arrow">›</text>
				</view>
				<view class="menu-item" @tap="goToContact">
					<text class="menu-icon">📞</text>
					<text class="menu-text">联系老师</text>
					<text class="menu-arrow">›</text>
				</view>
				<view class="menu-item" @tap="openCustomerService">
					<text class="menu-icon">💬</text>
					<text class="menu-text">客服咨询</text>
					<text class="menu-arrow">›</text>
				</view>
			</view>

			<!-- 退出登录 -->
			<view class="logout-section">
				<button class="logout-btn" @tap="handleLogout">退出登录</button>
			</view>
		</template>

		<view class="bottom-safe"></view>

		<!-- 老师微信二维码弹窗 -->
		<QrCodePopup
			:visible="showQrCode"
			@close="showQrCode = false"
		/>

		<!-- 编辑资料弹窗 -->
		<view class="edit-modal-mask" v-if="showEditModal" @tap.self="showEditModal = false">
			<view class="edit-modal">
				<text class="edit-modal-title">编辑资料</text>
				<view class="edit-field">
					<text class="edit-label">手机号</text>
					<input
						class="edit-input"
						type="number"
						placeholder="请输入手机号"
						maxlength="11"
						v-model="editForm.phone"
					/>
				</view>
				<view class="edit-field">
					<text class="edit-label">微信号</text>
					<input
						class="edit-input"
						type="text"
						placeholder="请输入微信号"
						v-model="editForm.wechatId"
					/>
				</view>
				<view class="edit-field">
					<text class="edit-label">来源渠道</text>
					<view class="channel-select">
						<view
							class="channel-tag"
							v-for="ch in channelOptions"
							:key="ch.id"
							:class="{ active: editForm.channel === ch.code }"
							@tap="editForm.channel = editForm.channel === ch.code ? '' : ch.code"
						>
							<text>{{ ch.name }}</text>
						</view>
					</view>
				</view>
				<view class="edit-actions">
					<button class="edit-cancel-btn" @tap="showEditModal = false">取消</button>
					<button class="edit-save-btn" @tap="saveEdit" :disabled="editSaving">
						{{ editSaving ? '保存中...' : '保存' }}
					</button>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import { wechatLogin, logout } from '@/utils/auth'
import { track } from '@/api/action'
import { getMyCoupons } from '@/api/coupon'
import { getMyTrialRecords } from '@/api/trial'
import { updateUserInfo } from '@/api/user'
import { getActiveChannels } from '@/api/channel'
import { getChannelName } from '@/utils/channel'
import { openCustomerService } from '@/utils/format'
import QrCodePopup from '@/components/QrCodePopup.vue'

const userStore = useUserStore()

const myCouponsCount = ref(0)
const watchCount = ref(0)
const actionCount = ref(0)
const showQrCode = ref(false)
const showEditModal = ref(false)
const editSaving = ref(false)
const editForm = ref({ phone: '', wechatId: '', channel: '' })
const channelOptions = ref([])

onMounted(async () => {
	try {
		channelOptions.value = await getActiveChannels()
	} catch (_) {}
	if (userStore.isLoggedIn) {
		loadUserData()
	}
})

async function loadUserData() {
	try {
		const [coupons, trialRecords] = await Promise.all([
			getMyCoupons().catch(() => []),
			getMyTrialRecords().catch(() => [])
		])
		myCouponsCount.value = Array.isArray(coupons) ? coupons.length : 0
		const records = Array.isArray(trialRecords) ? trialRecords : []
		watchCount.value = records.length
		actionCount.value = records.filter(r => r.isCompleted).length
	} catch (e) {
		console.error('加载用户数据失败:', e)
	}
}

async function handleLogin() {
	try {
		uni.showLoading({ title: '登录中...' })
		const channel = uni.getStorageSync('channel') || ''
		await wechatLogin(channel)
		uni.hideLoading()
		uni.showToast({ title: '登录成功', icon: 'success' })
		loadUserData()
	} catch (e) {
		uni.hideLoading()
		console.error('登录失败:', e)
		uni.showToast({ title: '登录失败，请重试', icon: 'none' })
	}
}

function handleLogout() {
	uni.showModal({
		title: '提示',
		content: '确定要退出登录吗？',
		success: (res) => {
			if (res.confirm) {
				logout()
				uni.showToast({ title: '已退出', icon: 'success' })
			}
		}
	})
}

function goToMyCoupons() {
	track('click_signup', { page: '/pages/user/index', extra: { action: 'go_coupon' } })
	track('click_coupon', { page: '/pages/user/index' })
	uni.switchTab({ url: '/pages/coupon/claim' })
}

function goToTrialHistory() {
	uni.navigateTo({ url: '/pages/trial/history' })
}

function goToMaterial() {
	track('claim_material', { page: '/pages/user/index' })
	uni.showModal({
		title: '领取学习资料',
		content: '请添加老师微信领取课程配套学习资料包',
		confirmText: '添加老师',
		success: (res) => {
			if (res.confirm) {
				showQrCode.value = true
			}
		}
	})
}

function goToOrders() {
	uni.navigateTo({ url: '/pages/orders/index' })
}

function goToContact() {
	track('click_signup', { page: '/pages/user/index', extra: { action: 'go_contact' } })
	track('click_wechat', { page: '/pages/user/index' })
	showQrCode.value = true
}

function goToEdit() {
	editForm.value = {
		phone: userStore.userInfo?.phone || '',
		wechatId: userStore.userInfo?.wechatId || '',
		channel: userStore.userInfo?.channel || ''
	}
	showEditModal.value = true
}

async function saveEdit() {
	const { phone, wechatId, channel } = editForm.value
	if (!phone && !wechatId && !channel) {
		uni.showToast({ title: '请至少填写一项', icon: 'none' })
		return
	}
	editSaving.value = true
	try {
		const data = {}
		if (phone) data.phone = phone
		if (wechatId) data.wechatId = wechatId
		if (channel) data.channel = channel
		const updated = await updateUserInfo(data)
		if (userStore.userInfo) {
			userStore.userInfo.phone = updated.phone || phone
			userStore.userInfo.wechatId = updated.wechatId || wechatId
			userStore.userInfo.channel = updated.channel || channel
		}
		showEditModal.value = false
		uni.showToast({ title: '保存成功', icon: 'success' })
	} catch (e) {
		uni.showToast({ title: '保存失败，请重试', icon: 'none' })
	} finally {
		editSaving.value = false
	}
}
</script>

<style lang="scss" scoped>
.user-page {
	min-height: 100vh;
	background: #f5f6fa;
}
.login-section { padding: 80rpx 32rpx 0; }
.login-card {
	background: #fff; border-radius: 24rpx; padding: 64rpx 32rpx;
	text-align: center; box-shadow: 0 4rpx 20rpx rgba(0,0,0,0.06);
}
.login-avatar {
	width: 120rpx; height: 120rpx; background: #f5f6fa;
	border-radius: 50%; display: flex; align-items: center;
	justify-content: center; margin: 0 auto 24rpx;
}
.avatar-placeholder { font-size: 64rpx; }
.login-title { font-size: 34rpx; font-weight: 600; color: #1a1a2e; display: block; margin-bottom: 8rpx; }
.login-desc { font-size: 26rpx; color: #999; display: block; margin-bottom: 32rpx; }
.login-btn {
	width: 100%; height: 80rpx; background: linear-gradient(135deg,#07c160,#06ad56);
	color: #fff; font-size: 30rpx; font-weight: 600; border-radius: 40rpx;
	display: flex; align-items: center; justify-content: center;
	box-shadow: 0 8rpx 24rpx rgba(7,193,96,0.3);
}
.login-features { display: flex; gap: 16rpx; margin-top: 32rpx; }
.feature-item { flex: 1; background: #fff; border-radius: 16rpx; padding: 24rpx; text-align: center; }
.feature-icon { font-size: 40rpx; display: block; margin-bottom: 8rpx; }
.feature-text { font-size: 22rpx; color: #666; }
.user-header {
	background: linear-gradient(135deg,#4A90D9,#357ABD);
	padding: 48rpx 32rpx 64rpx; display: flex; align-items: center; gap: 24rpx;
}
.user-avatar {
	width: 100rpx; height: 100rpx; border-radius: 50%;
	border: 4rpx solid rgba(255,255,255,0.3); flex-shrink: 0;
}
.user-info { flex: 1; }
.user-nickname { font-size: 34rpx; font-weight: 700; color: #fff; display: block; margin-bottom: 4rpx; }
.user-channel { font-size: 22rpx; color: rgba(255,255,255,0.8); }
.user-contact { font-size: 22rpx; color: rgba(255,255,255,0.9); display: block; margin-top: 4rpx; }
.user-contact-hint { font-size: 20rpx; color: rgba(255,255,255,0.6); display: block; margin-top: 4rpx; }
.edit-btn {
	font-size: 22rpx; color: #fff; background: rgba(255,255,255,0.2);
	border: 1px solid rgba(255,255,255,0.3); border-radius: 28rpx;
	height: 56rpx; line-height: 56rpx; padding: 0 24rpx;
}
.stats-section {
	display: flex; margin: -32rpx 32rpx 24rpx; background: #fff;
	border-radius: 16rpx; padding: 32rpx;
	box-shadow: 0 4rpx 16rpx rgba(0,0,0,0.06); position: relative; z-index: 2;
}
.stat-item { flex: 1; text-align: center; }
.stat-num { font-size: 36rpx; font-weight: 700; color: #1a1a2e; display: block; margin-bottom: 4rpx; }
.stat-label { font-size: 22rpx; color: #999; }
.menu-section { background: #fff; border-radius: 16rpx; margin: 0 32rpx 24rpx; overflow: hidden; }
.menu-item { display: flex; align-items: center; padding: 28rpx 24rpx; border-bottom: 1rpx solid #f5f5f5; }
.menu-item:last-child { border-bottom: none; }
.menu-item:active { background: #f9f9f9; }
.menu-icon { font-size: 36rpx; margin-right: 20rpx; }
.menu-text { flex: 1; font-size: 28rpx; color: #333; }
.menu-arrow { font-size: 28rpx; color: #ccc; }
.logout-section { padding: 32rpx; }
.logout-btn {
	width: 100%; height: 80rpx; background: #fff; color: #f5222d;
	font-size: 28rpx; border: 1px solid #f5222d; border-radius: 40rpx;
	display: flex; align-items: center; justify-content: center;
}
.bottom-safe { height: 40rpx; }
.edit-modal-mask {
	position: fixed; top: 0; left: 0; right: 0; bottom: 0;
	background: rgba(0,0,0,0.5); z-index: 100; display: flex; align-items: flex-end;
}
.edit-modal {
	width: 100%; background: #fff; border-radius: 24rpx 24rpx 0 0;
	padding: 40rpx 32rpx 60rpx;
}
.edit-modal-title {
	font-size: 32rpx; font-weight: 600; color: #1a1a2e;
	display: block; text-align: center; margin-bottom: 40rpx;
}
.edit-field { margin-bottom: 28rpx; }
.edit-label { font-size: 24rpx; color: #666; display: block; margin-bottom: 12rpx; }
.edit-input {
	width: 100%; height: 80rpx; background: #f5f6fa; border-radius: 12rpx;
	padding: 0 24rpx; font-size: 28rpx; color: #1a1a2e; box-sizing: border-box;
}
.channel-select { display: flex; flex-wrap: wrap; gap: 12rpx; }
.channel-tag {
	padding: 12rpx 24rpx; border: 2rpx solid #e0e0e0; border-radius: 32rpx;
	font-size: 24rpx; color: #666; background: #fafafa;
}
.channel-tag.active {
	border-color: #4A90D9; background: #e8f0fe; color: #4A90D9;
}
.channel-tag:active { opacity: 0.7; }
.edit-actions { display: flex; gap: 24rpx; margin-top: 40rpx; }
.edit-cancel-btn { flex: 1; height: 80rpx; background: #f5f6fa; color: #666; font-size: 28rpx; border-radius: 40rpx; }
.edit-save-btn {
	flex: 1; height: 80rpx; background: linear-gradient(135deg,#4A90D9,#357ABD);
	color: #fff; font-size: 28rpx; font-weight: 600; border-radius: 40rpx;
}
.edit-save-btn[disabled] { opacity: 0.6; }
</style>
