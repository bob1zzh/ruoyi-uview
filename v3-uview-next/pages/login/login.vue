<template>
	<view class="page-container">
		<image src="/static/imgs/01q.png" mode="aspectFill" class="background-image"></image>
		<!-- 使用u-navbar -->
		<u-navbar title=" " :safe-area-inset-top="true" :fixed="true" bgColor="transparent" left-icon=" "
			:placeholder="true" title-color="#333333" :autoBack="true">
		</u-navbar>
		<!-- 页面内容 -->
		<view class="page-content">
			<view class="login-container">
				<view class="logo-section">
					<view class="logo-placeholder">
						<image :src="logoUrl" mode="aspectFill" class="logo-image"></image>
					</view>
					<text class="app-name">小程序</text>
				</view>
				<view class="login-section">
					<button 
						class="login-btn-text" 
						open-type="getPhoneNumber" 
						@getphonenumber="handleGetPhoneNumber"
						:loading="loginLoading"
					>
						手机号快捷登录
					</button>

					<view class="agreement-section">
						<view class="checkbox-wrapper" @click="agreed = !agreed">
							<view class="custom-checkbox" :class="{ checked: agreed }">
								<text v-if="agreed" class="checkmark">✓</text>
							</view>
						</view>
						<text class="agreement-text">我已阅读并同意</text>
						<text class="agreement-link" @click.stop="goAgreement(1)">《用户协议》</text>
						<text class="agreement-text">和</text>
						<text class="agreement-link" @click.stop="goAgreement(2)">《隐私协议》</text>
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>

export default {
	data() {
		return {
			loginLoading: false,
			agreed: false,
			wxCode: '', // 存储 wx.login 获取的 code
			logoUrl: '/static/logo.png' // 后台未配置时用本地兜底
		}
	},
	methods: {
		/** 拉取后台协议配置中的预设小程序头像，作为登录 Logo */
		async loadLogo() {
			try {
				const res = await this.$request.post('/api/config/miniAvatarInfo', {}, {
					loading: false,
					showError: false
				})
				const avatar = res && res.data && res.data.avatar
				if (avatar) {
					this.logoUrl = this.$tools.fixImage(avatar)
				}
			} catch (e) {
				console.log('加载登录 Logo 失败，使用本地默认图', e)
			}
		},
		/** 打开协议详情：id=1用户协议，id=2隐私协议 */
		goAgreement(id) {
			this.$tools.goNext('/pagesTo/mine/set/xy?id=' + id)
		},
		// 获取微信登录 code（提前调用）
		async getWxLoginCode() {
			try {
				const res = await new Promise((resolve, reject) => {
					wx.login({
						success: resolve,
						fail: reject
					})
				})
				
				if (res.code) {
					this.wxCode = res.code
					console.log('获取微信登录 code:', res.code)
				}
			} catch (error) {
				console.error('获取微信登录 code 失败:', error)
			}
		},
		
		// 处理获取手机号
		async handleGetPhoneNumber(e) {
			if (!this.agreed) {
				uni.showToast({
					title: '请先同意用户协议和隐私协议',
					icon: 'none'
				})
				return
			}
			
			// 如果用户拒绝授权
			if (e.detail.errMsg && e.detail.errMsg.includes('deny')) {
				uni.showToast({
					title: '需要授权手机号才能登录',
					icon: 'none'
				})
				return
			}
			
			// 如果没有 code，重新获取
			if (!this.wxCode) {
				await this.getWxLoginCode()
			}
			
			const { iv, encryptedData } = e.detail
			
			if (!iv || !encryptedData || !this.wxCode) {
				uni.showToast({
					title: '获取手机号信息失败，请重试',
					icon: 'none'
				})
				return
			}
			
			this.loginLoading = true
			
			try {
				// 调用微信手机号登录接口
				const res = await api.wxMobileLogin({
					iv: iv,
					encryptedData: encryptedData,
					code: this.wxCode
				})
				
				console.log('微信手机号登录响应:', res)
				
				if (res.code === 0) {
					// 登录成功，存储token和用户信息
					const {
						token,
						user_id,
						username,
						nickname,
						mobile,
						avatar,
						score
					} = res.data || {}
					
					// 必须存储token
					if (!token) {
						uni.showToast({
							title: '登录失败：未获取到token',
							icon: 'none'
						})
						return
					}
					
					// 存储token到本地
					uni.setStorageSync('token', token)
					
				
					// 存储登录状态
					uni.setStorageSync('isLogin', true)
					
					// 触发登录成功事件，通知其他页面刷新数据
					uni.$emit('loginSuccess')
					
					uni.showToast({
						title: '登录成功',
						icon: 'success'
					})
					
					// 跳转到首页
					setTimeout(() => {
						uni.switchTab({
							url: '/pages/tababr/index'
						})
					}, 1500)
				} else {
					uni.showToast({
						title: res.msg || '登录失败',
						icon: 'none'
					})
					// 登录失败，重新获取 code
					await this.getWxLoginCode()
				}
			} catch (error) {
				console.error('登录失败:', error)
				uni.showToast({
					title: '登录失败，请重试',
					icon: 'none'
				})
				// 登录失败，重新获取 code
				await this.getWxLoginCode()
			} finally {
				this.loginLoading = false
			}
		},

	},
	
	onLoad() {
		this.loadLogo()
		// 页面加载时提前调用 wx.login 获取 code，避免登录失败
		this.getWxLoginCode()
	}
}
</script>

<style>
.page-container {
	min-height: 100vh;
	background-color: #f5f5f5;
	box-sizing: border-box;
}

.page-content {
	padding: 0;
	min-height: calc(100vh - 486rpx);
	display: flex;
	align-items: center;
	justify-content: center;
}

.background-image {
		position: absolute;
		top: 0;
		left: 0;
		width: 100%;
		z-index: 0;
		pointer-events: none;
	}

	.background-image-end {
		position: absolute;
		bottom: 0;
		left: 0;
		width: 100%;
		height: 736rpx;
		z-index: 0;
		pointer-events: none;
	}

.login-container {
	width: 100%;
	padding: 0 60rpx;
	z-index: 2;
}

.logo-section {
	text-align: center;
	margin-bottom: 100rpx;
}

.logo-placeholder {
	width: 160rpx;
	height: 160rpx;
	border-radius: 50%;
	border: 2rpx solid #e0e0e0;
	background-color: #ffffff;
	display: flex;
	align-items: center;
	justify-content: center;
	margin: 0 auto 40rpx auto;
}

.logo-image {
	width: 100%;
	height: 100%;
}
.logo-text {
	font-size: 28rpx;
	color: #333333;
	font-weight: bold;
}

.app-name {
	font-size: 36rpx;
	font-weight: bold;
	color: #333333;
}

.login-section {
	padding: 20rpx;

	bottom: 0;
	left: 0;
	right: 0;
}

.agreement-section {
	display: flex;
	align-items: center;
	justify-content: center;
	flex-wrap: wrap;
}

.checkbox-wrapper {
	margin-right: 8rpx;
}

.custom-checkbox {
	width: 32rpx;
	height: 32rpx;
	border: 2rpx solid #ccc;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	background-color: #ffffff;
}

.custom-checkbox.checked {
	border-color: #D67F12;
	background-color: #D67F12;
}

.checkmark {
	color: #ffffff;
	font-size: 20rpx;
	font-weight: bold;
}

.agreement-text {
	font-size: 24rpx;
	color: #333333;
	margin: 0 4rpx;
}

.login-btn-text {
	width: 686rpx;
	height: 86rpx;
	background: #D67F12;
	border-radius: 44rpx 44rpx 44rpx 44rpx;
	font-weight: 500;
	font-size: 30rpx;
	color: #FFFFFF;
	border: none;
	display: flex;
	margin-bottom: 40rpx;
	align-items: center;
	justify-content: center;
	transition: all 0.3s ease;
}

.agreement-link {
	font-size: 24rpx;
	color: #D67F12;
	text-decoration: none;
}

/* 账号密码登录按钮 */
.old-login-btn {
	margin-top: 40rpx;
	text-align: center;
	padding: 20rpx 0;
}

.old-login-text {
	font-size: 24rpx;
	color: #999999;
	text-decoration: underline;
}
</style>