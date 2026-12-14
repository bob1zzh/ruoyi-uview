<template>
	<view class="advice-container">
		<!-- 自定义导航栏 -->
		<u-navbar title="意见反馈" :safeAreaInsetTop="true" bgColor="#F7F6FA" :placeholder="true" :autoBack="true"
			:border="false" :titleStyle="{ fontSize: '36rpx', fontWeight: 'bold', color: '#000000' }">

		</u-navbar>

		<!-- 页面内容 -->
		<view class="content">
			<!-- 内容描述 -->
			<view class="form-section">
				<text class="section-title">内容描述</text>
				<view class="input-area">
					<textarea v-model="feedbackContent" class="feedback-input"
						placeholder="请留下您的宝贵意见或建议,我们将努力改进(反馈内容不少于10个字)" :maxlength="300" :show-confirm-bar="false"
						:adjust-position="true" :hold-keyboard="true"></textarea>
				</view>
			</view>
		</view>

		<!-- 提交按钮 -->
		<view class="submit-section">
			<button class="submit-btn" @click="submitFeedback">
				<text class="submit-text">{{ submitting ? '提交中...' : '提交' }}</text>
			</button>
		</view>
	</view>
</template>

<script>
	// import { titleStyle } from '@/utils/commonStyles.js'
	export default {
		data() {
			return {
				feedbackContent: '', // 反馈内容
				submitting: false, // 提交状态
			}
		},
		computed: {
			// 是否可以提交
			canSubmit() {
				return this.feedbackContent.trim().length >= 10 && !this.submitting
			}
		},
		methods: {
			// 提交反馈
			async submitFeedback() {
				if (!this.canSubmit) {
					if (this.feedbackContent.trim().length < 10) {
						uni.showToast({
							title: '反馈内容不少于10个字',
							icon: 'none'
						})
					}
					return
				}

				this.submitting = true
				uni.showLoading({
					title: '提交中...'
				})

				try {
					// 调用反馈接口
					await this.submitToServer()

					uni.hideLoading()
					uni.showToast({
						title: '提交成功',
						icon: 'success'
					})

					// 清空表单
					this.feedbackContent = ''

					// 延迟返回上一页
					setTimeout(() => {
						uni.navigateBack()
					}, 1500)

				} catch (error) {
					console.error('提交反馈失败:', error)
					uni.hideLoading()
					uni.showToast({
						title: '提交失败，请重试',
						icon: 'none'
					})
				} finally {
					this.submitting = false
				}
			},

			// 提交到服务器
			submitToServer() {
				return new Promise((resolve, reject) => {
					// 获取用户信息
					const userInfo = uni.getStorageSync('userInfo')
					if (!userInfo || !userInfo.sessionid) {
						reject(new Error('用户未登录'))
						return
					}

					// 获取appid和ssid
					const appid = userInfo.memberInfo?.app_id || 1
					const ssid = userInfo.sessionid

					// 准备请求参数
					const requestData = {
						info: this.feedbackContent.trim()
					}

					// 调用反馈接口
					uni.request({
						url: `https://admin.yueyuehao.com.cn/api/vppz/user/feedback?appid=${appid}&ssid=${ssid}`,
						method: 'POST',
						header: {
							'Content-Type': 'application/json'
						},
						data: requestData,
						success: (res) => {
							if (res.data && res.data.code === 1) {
								resolve(res.data)
							} else {
								reject(new Error(res.data?.msg || '提交失败'))
							}
						},
						fail: (err) => {
							reject(new Error(err.errMsg || '网络请求失败'))
						}
					})
				})
			}
		}
	}
</script>

<style>
	.advice-container {
		min-height: 100vh;
		background-color: #F8F8F8;
		display: flex;
		flex-direction: column;
		padding-bottom: 120rpx;
		box-sizing: border-box;
	}

	.navbar-right {
		display: flex;
		align-items: center;
		margin-right: 20rpx;
	}

	.navbar-toggle {
		display: flex;
		align-items: center;
		background-color: #F0F0F0;
		border-radius: 30rpx;
		padding: 8rpx 16rpx;
		gap: 10rpx;
	}

	.toggle-dots {
		font-size: 24rpx;
		color: #666;
		font-weight: bold;
	}

	.toggle-circle {
		width: 24rpx;
		height: 24rpx;
		background-color: #1890FF;
		border-radius: 50%;
	}

	.content {
		flex: 1;
		padding: 20rpx;
	}

	.form-section {
		background-color: #FFFFFF;
		border-radius: 20rpx;
		padding: 30rpx;
	}

	.section-title {
		font-size: 32rpx;
		color: #000000;
		font-weight: bold;
		margin-bottom: 20rpx;
	}

	.input-area {
		background-color: #F8F8F8;
		border-radius: 12rpx;
		margin-top: 20rpx;
		padding: 20rpx;
	}

	.feedback-input {
		width: 100%;

		font-size: 28rpx;
		color: #333;
		line-height: 1.6;
		border: none;
		outline: none;
		resize: none;
		background: transparent;
	}

	.feedback-input::placeholder {
		color: #999999;
	}

	.submit-section {
		position: fixed;
		left: 0;
		right: 0;
		bottom: 0;
		padding: 30rpx 20rpx;
		background-color: #FFFFFF;
		box-sizing: border-box;
		box-shadow: 0 -2rpx 8rpx rgba(0, 0, 0, 0.1);
	}

	.submit-btn {
		width: 100%;
		height: 88rpx;
		background-color: #1890FF;
		border-radius: 44rpx;
		border: none;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.submit-btn::after {
		border: none;
	}


	.submit-text {
		font-size: 32rpx;
		color: #FFFFFF;
		font-weight: 500;
	}
</style>