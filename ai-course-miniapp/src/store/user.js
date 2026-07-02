/**
 * 全局状态管理 - 用户模块
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login } from '@/api/user'

export const useUserStore = defineStore('user', () => {
	// state
	const userInfo = ref(uni.getStorageSync('userInfo') || null)
	const token = ref(uni.getStorageSync('token') || '')

	// getters
	const isLoggedIn = computed(() => !!token.value)
	const nickname = computed(() => userInfo.value?.nickname || '微信用户')
	const avatarUrl = computed(() => userInfo.value?.avatarUrl || '')

	// actions
	function setUser(info) {
		userInfo.value = info
		uni.setStorageSync('userInfo', info)
	}

	function setToken(t) {
		token.value = t
		uni.setStorageSync('token', t)
	}

	function clearUser() {
		userInfo.value = null
		token.value = ''
		uni.removeStorageSync('userInfo')
		uni.removeStorageSync('token')
	}

	/**
	 * 自动登录：检查是否有 token，如果有则恢复登录状态
	 */
	async function autoLogin() {
		const savedToken = uni.getStorageSync('token')
		const savedUser = uni.getStorageSync('userInfo')
		if (savedToken && savedUser) {
			token.value = savedToken
			userInfo.value = savedUser
		}
	}

	/**
	 * 刷新登录（用于 token 过期后重试）
	 * 修复：不能用空 code 调用登录接口，需先通过 wx.login() 获取新 code
	 */
	async function refreshLogin() {
		return new Promise((resolve, reject) => {
			uni.login({
				provider: 'weixin',
				success: (loginRes) => {
					const code = loginRes.code
					if (!code) {
						clearUser()
						reject(new Error('获取微信 code 失败'))
						return
					}
					const channel = uni.getStorageSync('channel') || ''
					login({ code, channel })
						.then(res => {
							setToken(res.token)
							setUser(res.userInfo)
							resolve(res)
						})
						.catch(e => {
							clearUser()
							reject(e)
						})
				},
				fail: (err) => {
					clearUser()
					reject(err)
				}
			})
		})
	}

	return {
		userInfo,
		token,
		isLoggedIn,
		nickname,
		avatarUrl,
		setUser,
		setToken,
		clearUser,
		autoLogin,
		refreshLogin
	}
})
