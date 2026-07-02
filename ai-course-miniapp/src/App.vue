<template>
	<view class="app">
		<slot />
	</view>
</template>

<script setup>
import { onLaunch, onShow } from '@dcloudio/uni-app'
import { useUserStore } from '@/store/user'
import { setRefreshHandler } from '@/api/request'

onLaunch(() => {
	console.log('AI课程小程序启动')
	const userStore = useUserStore()

	setRefreshHandler(() => userStore.refreshLogin())

	userStore.autoLogin()
})

onShow(() => {
	const channel = getChannelParam()
	if (channel) {
		uni.setStorageSync('channel', channel)
	}
})

function getChannelParam() {
	const query = uni.getLaunchOptionsSync()?.query
	return query?.channel || uni.getStorageSync('channel') || ''
}
</script>

<style>
/* 全局样式在 uni.scss 中定义 */
</style>
