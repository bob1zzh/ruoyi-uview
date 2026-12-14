<template>
	<view class="set-container">
		<!-- 自定义导航栏 -->
		<u-navbar title="设置" :safeAreaInsetTop="true" :placeholder="true" :autoBack="true" 
		titleStyle="font-size: 36rpx; color: #000; font-weight: bold;" bgColor="#F7F6FA">
		
	</u-navbar>

		<!-- 设置选项列表 -->
		<view class="settings-list">
			<view class="setting-item" @click="goToXy(1)">
				<view class="item-content">
					<text class="item-title">用户协议</text>
				</view>
				<u-icon name="arrow-right" color="#C7C7CC" size="16"></u-icon>
			</view>

			<view class="setting-item" @click="goToXy(2)">
				<view class="item-content">
					<text class="item-title">隐私协议</text>
				</view>
				<u-icon name="arrow-right" color="#C7C7CC" size="16"></u-icon>
			</view>

			<view class="setting-item" @click="goToSetPhone">
				<view class="item-content">
					<text class="item-title">修改手机号</text>
				</view>
				<u-icon name="arrow-right" color="#C7C7CC" size="16"></u-icon>
			</view>
			<view class="setting-item" @click="goToSetPass">
				<view class="item-content">
					<text class="item-title">修改密码</text>
				</view>
				<u-icon name="arrow-right" color="#C7C7CC" size="16"></u-icon>
			</view>
			
		</view>
		<!-- 退出登录按钮 -->
		<view class="logout-section">
			<button class="logout-btn" @click="logout">退出登录</button>
		</view>

	</view>
</template>

<script>

	export default {
		data() {
			return {
	
			}
		},
		onLoad() {
	
		},
		methods: {

			goToXy(id) {
				this.$tools.goNext('/pagesTo/mine/set/xy?id=' + id)
			},

			goToSetPass() {
				this.$tools.goNext('/pagesTo/mine/set/resetPass')
			},

			goToSetPhone() {
				this.$tools.goNext('/pagesTo/mine/set/resetPhone')
			},

			// 退出登录
			logout() {
				uni.showModal({
					title: '确认退出',
					content: '确定要退出登录吗？',
					success: (res) => {
						if (res.confirm) {
							uni.removeStorageSync('userInfo')
							uni.removeStorageSync('token')
							this.$tools.showToast('已退出登录')
							setTimeout(() => {
								uni.reLaunch({
									url: '/pages/login/login'
								})
							}, 1500)
						}
					}
				})
			}
		}
	}
</script>

<style lang="scss" scoped>
	.set-container {
		height: 100vh;
		background-color: #F7F6FA;

		/* 为底部固定按钮留出空间 */
	}

	.settings-list {
		background-color: #FFFFFF;
		margin: 20rpx;
		border-radius: 20rpx;
		overflow: hidden;
	}

	.setting-item {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 30rpx;
		border-bottom: 1rpx solid #f0f0f0;
		transition: background-color 0.2s;
	}

	.setting-item:last-child {
		border-bottom: none;
	}

	.setting-item:active {
		background-color: #f8f8f8;
	}

	.item-content {
		flex: 1;
	}

	.item-title {
		font-weight: 400;
		font-size: 28rpx;
		color: #000000
	}

	/* 退出登录按钮样式 */
	.logout-section {
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		padding: 20rpx;
		background-color: #fff;
		border-top: 1rpx solid #f0f0f0;
		z-index: 999;
	}

	.logout-btn {
		width: 100%;
		height: 88rpx;
		background: #3D89E7;
		color: #fff;
		font-size: 32rpx;
		font-weight: bold;
		border: none;
		border-radius: 50rpx 50rpx 50rpx 50rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		transition: all 0.3s;
	}

	.logout-btn:active {
		background-color: #1a7a6b;
		transform: scale(0.98);
	}
</style>