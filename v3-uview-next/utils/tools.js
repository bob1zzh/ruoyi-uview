import { config } from './request.js'

// 来自 vite.config.ts define 注入
const appConfig = __APP_CONFIG__

/** 拼接上传地址：统一使用 request 的 baseURL */
function getUploadUrl() {
	const base = (config.baseURL || '').replace(/\/$/, '')
	return base + '/common/upload'
}

/** 上传请求头：与 request 一致带 Authorization */
function getUploadHeader() {
	const header = {}
	const token = uni.getStorageSync('token') || ''
	if (token) {
		header['Authorization'] = `Bearer ${token}`
	}
	return header
}

var tools = {
	/** 高德 Web 服务 Key（vite.config.ts → amapWebKey） */
	amapWebKey: appConfig.amapWebKey || '',

	/**
	 * 上传文件/图片
	 * @param {String} filePath 本地临时路径
	 * @returns {Promise}
	 */
	upload(filePath) {
		return new Promise((resolve) => {
			uni.showLoading({ title: '上传中', mask: true })
			uni.uploadFile({
				url: getUploadUrl(),
				filePath,
				header: getUploadHeader(),
				name: 'file',
				success: (res) => {
					try {
						resolve(JSON.parse(res.data))
					} catch (e) {
						resolve({ msg: '响应解析失败' })
					}
				},
				fail: () => {
					uni.showToast({ title: '上传失败，请重试', icon: 'none' })
					resolve({ msg: '上传失败' })
				},
				complete: () => {
					uni.hideLoading()
				}
			})
		})
	},

	/**
	 * 图片地址补全（相对路径拼 baseURL，完整 URL 原样返回）
	 */
	fixImage(path) {
		if (!path) return path
		if (/^https?:\/\//i.test(path) || path.startsWith('data:') || path.startsWith('blob:')) {
			return path
		}
		const base = (config.baseURL || '').replace(/\/$/, '')
		if (path.startsWith('/')) {
			return base + path
		}
		return base + '/' + path
	},

	/** 轻提示 */
	showToast(txt) {
		uni.showToast({
			title: txt || '',
			icon: 'none'
		})
	},

	/** 跳转下一页 */
	goNext(url) {
		uni.navigateTo({
			url,
			fail: (err) => {
				console.log(err)
			}
		})
	},

	/** 返回上一页 */
	goBack(num = 1) {
		uni.navigateBack({
			delta: num,
			fail: (err) => {
				console.log(err)
			}
		})
	},

	/** 提示后延迟返回 */
	goBackLater(num = 1, msg) {
		if (msg) {
			this.showToast(msg)
		}
		setTimeout(() => {
			uni.navigateBack({ delta: num })
		}, 500)
	},

	/** 跳转 TabBar */
	goSwitchTab(url) {
		uni.switchTab({ url })
	},

	/** 关闭所有页面并跳转 */
	goReLaunch(url) {
		uni.reLaunch({ url })
	},

	/** 关闭当前页并跳转 */
	goRedirectTo(url) {
		uni.redirectTo({ url })
	},

	/** 预览单张图片 */
	lookImg(url) {
		uni.previewImage({
			current: 0,
			urls: [tools.fixImage(url)]
		})
	},

	/** 拨打电话 */
	tellPhone(phoneNumber) {
		uni.makePhoneCall({ phoneNumber })
	},

	/** 是否为空 */
	isEmpty(data) {
		return data === '' || data == null || data === 'null' || data === 'Null'
	},

	/** 是否手机号 */
	isPhone(val) {
		return /^1[3-9]\d{9}$/.test(val)
	},

	/** 手机号中间四位脱敏 */
	formatPhone(phone) {
		if (phone == null || phone === '') return ''
		const str = String(phone)
		if (str.length < 7) return str
		return str.substr(0, 3) + '****' + str.substr(7)
	}
}

export default tools
