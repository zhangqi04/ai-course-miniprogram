/**
 * 用户认证工具
 */
import { login } from '@/api/user'
import { useUserStore } from '@/store/user'

/**
 * 微信登录
 * 调用 uni.login 获取 code，然后请求后端登录接口。
 * 注意：uni.getUserProfile 已于微信基础库 2.27.1 起废弃并停止工作，
 *       昵称/头像改为在用户设置页面通过 <button open-type="chooseAvatar"> 组件采集。
 */
export function wechatLogin(channel = '') {
	return new Promise((resolve, reject) => {
		uni.login({
			provider: 'weixin',
			success: (loginRes) => {
				const code = loginRes.code
				if (!code) {
					reject(new Error('获取微信 code 失败'))
					return
				}
				login({
					code,
					channel: channel || uni.getStorageSync('channel') || ''
				}).then(res => {
					uni.setStorageSync('token', res.token)
					const userStore = useUserStore()
					userStore.setUser(res.userInfo)
					userStore.setToken(res.token)
					resolve(res)
				}).catch(reject)
			},
			fail: (err) => {
				reject(err)
			}
		})
	})
}

/**
 * 检查登录状态
 */
export function isLoggedIn() {
	return !!uni.getStorageSync('token')
}

/**
 * 退出登录
 */
export function logout() {
	uni.removeStorageSync('token')
	uni.removeStorageSync('userInfo')
	const userStore = useUserStore()
	userStore.clearUser()
}
