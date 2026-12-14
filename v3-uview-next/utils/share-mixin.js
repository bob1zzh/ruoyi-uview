/**
 * 全局分享混入（微信小程序）
 * - 转发好友：onShareAppMessage
 * - 分享到朋友圈：onShareTimeline
 * 页面若自行实现同名钩子，会覆盖本混入的默认行为（uni-app 页面级优先）。
 * 默认标题 / 图片 / 兜底路径请到根目录 vite.config.ts 的「配置区域」修改
 */

// 来自 vite.config.ts define 注入
const appConfig = __APP_CONFIG__
const DEFAULT_SHARE_TITLE = appConfig.shareTitle || ''
const DEFAULT_SHARE_IMAGE = appConfig.shareImage || '/static/logo.png'
const SHARE_FALLBACK_PATH = appConfig.shareFallbackPath || '/pages/tabbar/index'

function normalizeShareImage(url) {
	if (!url) return ''
	const raw = String(url).trim()
	if (!raw) return ''
	return raw
}

function buildCurrentPageSharePath() {
	try {
		const pages = getCurrentPages()
		if (!pages.length) {
			return SHARE_FALLBACK_PATH
		}
		const cur = pages[pages.length - 1]
		if (cur.$page && cur.$page.fullPath) {
			const fp = cur.$page.fullPath
			return fp.startsWith('/') ? fp : `/${fp}`
		}
		let route = cur.route || SHARE_FALLBACK_PATH.replace(/^\//, '')
		if (route[0] !== '/') {
			route = `/${route}`
		}
		const opts = cur.options || {}
		const keys = Object.keys(opts)
		if (!keys.length) {
			return route
		}
		const qs = keys.map((k) => `${k}=${encodeURIComponent(opts[k])}`).join('&')
		return `${route}?${qs}`
	} catch (e) {
		return SHARE_FALLBACK_PATH
	}
}

const shareMixin = {
	// #ifdef MP-WEIXIN
	onShareAppMessage() {
		const imageUrl = normalizeShareImage(DEFAULT_SHARE_IMAGE)
		return {
			title: DEFAULT_SHARE_TITLE,
			path: buildCurrentPageSharePath(),
			imageUrl
		}
	},
	onShareTimeline() {
		const pathWithQuery = buildCurrentPageSharePath()
		const i = pathWithQuery.indexOf('?')
		const query = i >= 0 ? pathWithQuery.slice(i + 1) : ''
		const imageUrl = normalizeShareImage(DEFAULT_SHARE_IMAGE)
		return {
			title: DEFAULT_SHARE_TITLE,
			query,
			imageUrl
		}
	}
	// #endif
}

export default shareMixin
