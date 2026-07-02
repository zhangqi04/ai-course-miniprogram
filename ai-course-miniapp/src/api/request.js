/**
 * HTTP 请求封装
 * - 统一 baseURL
 * - 自动注入 token
 * - 统一错误处理
 * - 渠道参数自动附加
 *
 * 注意：本文件不直接 import store/user，避免形成循环依赖：
 *   request → store/user → api/user → request
 * 刷新逻辑由 App.vue 启动时通过 setRefreshHandler() 注入。
 */

// ============================================================
// BASE_URL 配置说明（按实际场景选一行，其余注释掉）
// ============================================================

// ① PC模拟器（WeChat DevTools 内置模拟器）
//    Windows 可以直接访问 WSL2 的虚拟网卡 IP，无需 portproxy
//    WSL2 IP 通过 WSL 终端运行 `hostname -I` 获取，每次重启可能变化
const BASE_URL = 'http://localhost:8080'

// ② 真机调试 / 手机预览（手机与电脑在同一WiFi + portproxy已配置）
//    前提：手机和PC在同一局域网，且已在Windows管理员PowerShell执行过端口代理
// const BASE_URL = 'http://10.4.22.47:8080'

// ③ 线上正式环境（上线前替换为 HTTPS 域名）
// const BASE_URL = 'https://api.your-domain.com'

// ------------------------------------------------------------
// WSL2 端口代理配置（只需执行一次，重启后重新执行）
// 在 Windows 管理员 PowerShell 运行：
//
//   # 1. 查询 WSL2 IP（每次重启可能变化）
//   bash -c "hostname -I | awk '{print $1}'"
//
//   # 2. 添加端口转发（将 <WSL2_IP> 替换为上一步查到的 IP）
//   netsh interface portproxy add v4tov4 listenport=8080 listenaddress=0.0.0.0 connectport=8080 connectaddress=<WSL2_IP>
//
//   # 3. 添加防火墙规则（允许外部访问 8080）
//   netsh advfirewall firewall add rule name="WSL2 8080" dir=in action=allow protocol=TCP localport=8080
//
//   # 4. 验证：手机浏览器访问 http://10.4.22.47:8080/api/landing 能返回 JSON 即成功
//
// 当前已检测到的地址：
//   Windows 局域网 IP : 10.4.22.47
//   WSL2 IP           : 172.27.48.178
// ------------------------------------------------------------

// 请求中标记，防止重复刷新 token
let isRefreshing = false
let pendingQueue = []

// 由 App.vue 在启动时注入的 token 刷新函数（userStore.refreshLogin）
let _refreshHandler = null

/**
 * 注册 token 刷新回调（由 App.vue onLaunch 调用，避免循环 import）
 * @param {Function} fn - 返回 Promise 的刷新函数
 */
export function setRefreshHandler(fn) {
	_refreshHandler = fn
}

function getToken() {
	return uni.getStorageSync('token')
}

function getChannel() {
	return uni.getStorageSync('channel') || ''
}

/**
 * 核心请求函数
 */
function request(url, options = {}) {
	const token = getToken()
	const channel = getChannel()

	// 构建请求头
	const header = {
		'Content-Type': 'application/json',
		...options.header
	}
	if (token) {
		header['Authorization'] = `Bearer ${token}`
	}

	// 构建 query 参数（自动附加 channel）
	let queryStr = ''
	const params = { ...options.params }
	if (channel && !params.channel) {
		params.channel = channel
	}
	if (Object.keys(params).length > 0) {
		queryStr = '?' + Object.entries(params)
			.map(([k, v]) => `${encodeURIComponent(k)}=${encodeURIComponent(v)}`)
			.join('&')
	}

	return new Promise((resolve, reject) => {
		uni.request({
			url: BASE_URL + url + queryStr,
			method: options.method || 'GET',
			data: options.data,
			header,
			timeout: 15000,
			success: (res) => {
				const { code, message, data } = res.data || {}
				if (code === 200) {
					resolve(data)
				} else if (code === 401) {
					handleTokenExpired(url, options, resolve, reject)
				} else {
					reject({ code, message: message || '请求失败' })
				}
			},
			fail: () => {
				reject({ code: -1, message: '网络异常，请检查网络连接' })
			}
		})
	})
}

/**
 * Token 过期处理
 * 仅在"曾经登录过（有旧 token）"时才尝试自动刷新。
 * 若从未登录（无 token），直接 reject，让页面自己处理未登录态，
 * 避免消耗 wx.login() code 导致用户手动登录时 code 已失效。
 */
function handleTokenExpired(url, options, resolve, reject) {
	// 从未登录 → 不自动刷新
	if (!getToken()) {
		reject({ code: 401, message: '请先登录' })
		return
	}

	if (isRefreshing) {
		pendingQueue.push({ url, options, resolve, reject })
		return
	}

	// 未注册刷新函数（App.vue 尚未初始化），降级处理
	if (typeof _refreshHandler !== 'function') {
		uni.removeStorageSync('token')
		reject({ code: 401, message: '登录已过期，请重新登录' })
		return
	}

	isRefreshing = true

	_refreshHandler()
		.then(() => {
			isRefreshing = false
			request(url, options).then(resolve).catch(reject)
			pendingQueue.forEach(item => {
				request(item.url, item.options).then(item.resolve).catch(item.reject)
			})
			pendingQueue = []
		})
		.catch(() => {
			isRefreshing = false
			pendingQueue = []
			uni.removeStorageSync('token')
			uni.switchTab({ url: '/pages/index/index' })
			reject({ code: 401, message: '登录已过期，请重新登录' })
		})
}

// === HTTP 方法快捷导出 ===
export function get(url, params) {
	return request(url, { method: 'GET', params })
}

export function post(url, data) {
	return request(url, { method: 'POST', data })
}

export function put(url, data) {
	return request(url, { method: 'PUT', data })
}

export function del(url) {
	return request(url, { method: 'DELETE' })
}

export default request
