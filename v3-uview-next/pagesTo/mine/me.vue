<template>
	<view class="page-container">
		<u-navbar title="我的" :safeAreaInsetTop="true" :placeholder="true" :autoBack="false" leftIcon=" "
			titleStyle="font-size: 36rpx; color: #FFF; font-weight: bold;" bgColor="transparent">
		</u-navbar>
		<!-- 顶部固定背景图 -->
		<view class="top-bg">
			<image src="/static/nk.png" mode="aspectFill" class="bg-image"></image>
		</view>
		<view class="content">
			<!-- 用户信息区域 -->
			<view class="user-header" @click="goToUserInfo">
				<image :src="avatarUrl" mode="aspectFill" class="user-avatar"></image>
				<view class="user-info">
					<text class="username">{{ userName }}</text>
					<text class="user-id">{{ userSub }}</text>
				</view>
			</view>

			<!-- 功能列表 -->
			<view class="menu-list">
				<view class="menu-item" @click="goToPage('/pagesTo/mine/set/xy?id=3')">
					<view class="menu-left">
						<view class="menu-icon-bg shadow-1">
							<image src="/static/e.png" mode="aspectFit" class="w72 h72"></image>
						</view>
						<text class="menu-text">关于我们</text>
					</view>
					<u-icon name="arrow-right" size="16" color="#999"></u-icon>
				</view>

				<button class="menu-item-btn" open-type="contact">
					<view class="menu-item">
						<view class="menu-left">
							<view class="menu-icon-bg shadow-2">
								<image src="/static/r.png" mode="contain" class="w72 h72"></image>
							</view>
							<text class="menu-text">客服中心</text>
						</view>
						<u-icon name="arrow-right" size="16" color="#999"></u-icon>
					</view>
				</button>

				<view class="menu-item" @click="goToPage('/pagesTo/mine/advice')">
					<view class="menu-left">
						<view class="menu-icon-bg shadow-3">
							<image src="/static/q.png" mode="aspectFit" class="w72 h72"></image>
						</view>
						<text class="menu-text">意见反馈</text>
					</view>
					<u-icon name="arrow-right" size="16" color="#999"></u-icon>
				</view>

				<view class="menu-item" @click="goToPage('/pagesTo/mine/set/set')">
					<view class="menu-left">
						<view class="menu-icon-bg shadow-4">
							<image src="/static/w.png" mode="aspectFit" class="w72 h72"></image>
						</view>
						<text class="menu-text">设置中心</text>
					</view>
					<u-icon name="arrow-right" size="16" color="#999"></u-icon>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				loggedIn: false,
				userName: '点击登录',
				userSub: '登录后查看个人信息',
				avatarUrl: '/static/default-avatar.png',
				/** 后台「系统配置 → 预设头像」 */
				presetAvatar: '',
				form: {}
			}
		},
		onShow() {
			this.loadPresetAvatar()
			this.loadUserInfo()
		},
		methods: {
			fallbackAvatar() {
				return this.presetAvatar || '/static/default-avatar.png'
			},
			isEmptyOrPlaceholderAvatar(avatar) {
				const a = String(avatar || '').trim()
				if (!a) return true
				if (a.indexOf('dicebear.com') !== -1) return true
				if (a.indexOf('/static/default-avatar') !== -1) return true
				if (a.indexOf('/default/default-avatar') !== -1) return true
				if (a.indexOf('avatar-placeholder') !== -1) return true
				if (a.indexOf('/static/e.png') !== -1) return true
				return false
			},
			resolveAvatar(avatar) {
				if (this.isEmptyOrPlaceholderAvatar(avatar)) {
					return this.fallbackAvatar()
				}
				return this.$tools.fixImage(avatar) || this.fallbackAvatar()
			},
			async loadPresetAvatar() {
				try {
					const res = await this.$request.post('/api/config/miniAvatarInfo', {}, { loading: false, showError: false })
					if ((res.code === 0 || res.code === 200) && res.data && res.data.avatar) {
						this.presetAvatar = this.$tools.fixImage(res.data.avatar)
						if (!this.loggedIn || this.isEmptyOrPlaceholderAvatar(this.avatarUrl)) {
							this.avatarUrl = this.presetAvatar
						}
					}
				} catch (e) {}
			},
			applyUser(user) {
				this.form = user || {}
				this.loggedIn = true
				this.userName = user.nickname || user.phone || user.username || '用户'
				this.userSub = user.id ? ('ID: ' + user.id) : '已登录'
				this.avatarUrl = this.resolveAvatar(user.avatar)
				try {
					uni.setStorageSync('userInfo', user)
				} catch (e) {}
			},
			resetGuest() {
				this.loggedIn = false
				this.userName = '点击登录'
				this.userSub = '登录后查看个人信息'
				this.avatarUrl = this.fallbackAvatar()
				this.form = {}
			},
			async loadUserInfo() {
				const token = uni.getStorageSync('token')
				if (!token) {
					this.resetGuest()
					return
				}
				try {
					const res = await this.$request.post('/api/auth/info', {}, { loading: false })
					if ((res.code === 0 || res.code === 200) && res.data) {
						this.applyUser(res.data)
					} else {
						this.resetGuest()
					}
				} catch (e) {
					const cached = uni.getStorageSync('userInfo')
					if (cached && (cached.id || cached.userId)) {
						this.applyUser(cached)
					} else {
						this.resetGuest()
					}
				}
			},
			goToUserInfo() {
				if (!this.loggedIn) {
					this.$tools.goNext('/pages/login/login')
					return
				}
				this.$tools.goNext('/pagesTo/mine/userInfo')
			},
			goToPage(url) {
				this.$tools.goNext(url)
			}
		}
	}
</script>

<style>
	.page-container {
		min-height: 100vh;
		background-color: #F8F8F8;
		position: relative;
		overflow-x: hidden;
		overflow-y: auto;
	}

	.top-bg {
		position: absolute;
		top: 0;
		left: 0;
		width: 100%;
		height: 474rpx;
		z-index: 0;
		overflow: hidden;
		pointer-events: none;
	}

	.bg-image {
		width: 100%;
		height: 100%;
		display: block;
		position: absolute;
		top: 0;
		left: 0;
	}

	.content {
		padding: 0 20rpx 20rpx;
		box-sizing: border-box;
		position: relative;
		z-index: 1;
	}

	.user-header {
		display: flex;
		flex-direction: row;
		align-items: center;
		padding: 40rpx 20rpx;
		margin-bottom: 0rpx;
	}

	.user-avatar {
		width: 116rpx;
		height: 116rpx;
		border-radius: 50%;
		margin-right: 30rpx;
		flex-shrink: 0;
		background: #fff;
	}

	.user-info {
		display: flex;
		flex-direction: column;
		justify-content: center;
	}

	.username {
		font-weight: bold;
		font-size: 36rpx;
		color: #FFFFFF;
		line-height: 1.2;
		margin-bottom: 10rpx;
	}

	.user-id {
		font-weight: 500;
		font-size: 28rpx;
		color: #FFFFFF;
		line-height: 1.2;
	}

	.menu-list {
		background: #fff;
		border-radius: 24rpx;
		overflow: hidden;
		margin-top: 20rpx;
	}

	.menu-item-btn {
		padding: 0;
		margin: 0;
		background: transparent;
		border: none;
		line-height: normal;
		width: 100%;
		text-align: left;
	}

	.menu-item-btn::after {
		border: none;
	}

	.menu-item {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 28rpx 24rpx;
		border-bottom: 1rpx solid #f3f4f6;
	}

	.menu-item:last-child {
		border-bottom: none;
	}

	.menu-left {
		display: flex;
		align-items: center;
		gap: 20rpx;
	}

	.menu-icon-bg {
		width: 72rpx;
		height: 72rpx;
		border-radius: 18rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		overflow: hidden;
	}

	.w72 {
		width: 72rpx;
		height: 72rpx;
	}

	.h72 {
		height: 72rpx;
	}

	.menu-text {
		font-size: 30rpx;
		color: #111;
	}

	.shadow-1 { background: #EEF4FF; }
	.shadow-2 { background: #ECFDF5; }
	.shadow-3 { background: #FFF7ED; }
	.shadow-4 { background: #F3F4F6; }
</style>
