<template>
	<view class="page-container">
		<u-navbar title="修改手机号" :safeAreaInsetTop="true" :placeholder="true" :autoBack="true"
			titleStyle="font-size: 36rpx; color: #000; font-weight: bold;" bgColor="#F7F6FA">

		</u-navbar>
		<view class="content">
			<!-- 表单区域 -->
			<view class="form-container">
				<!-- 旧手机号 -->
				<view class="form-item">
					<text class="form-label">旧手机号</text>
					<input class="form-input" v-model="formData.oldPhone" placeholder="请输入旧手机号" type="number"
						maxlength="11" />
				</view>

				<!-- 新手机号 -->
				<view class="form-item">
					<text class="form-label">新手机号</text>
					<input class="form-input" v-model="formData.newPhone" placeholder="请输入新手机号" type="number"
						maxlength="11" />
				</view>

				<!-- 验证码 -->
				<view class="form-item">
					<text class="form-label">验证码</text>
					<view class="code-input-wrapper">
						<input class="form-input code-input" v-model="formData.verifyCode" placeholder="请输入验证码"
							type="number" maxlength="6" />
						<button class="code-btn" :class="{ disabled: codeButtonDisabled }" @click="getVerifyCode"
							:disabled="codeButtonDisabled">
							{{ codeButtonText }}
						</button>
					</view>
				</view>
			</view>

			<!-- 保存按钮 -->
			<view class="submit-container">
				<button class="submit-btn" @click="submitForm">保存</button>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				formData: {
					oldPhone: '',
					newPhone: '',
					verifyCode: ''
				},
				codeButtonText: '获取验证码',
				codeButtonDisabled: false,
				countdown: 0
			}
		},
		methods: {
			getVerifyCode() {
				// 验证新手机号
				if (!this.formData.newPhone) {
					uni.showToast({
						title: '请输入新手机号',
						icon: 'none'
					})
					return
				}

				if (!/^1[3-9]\d{9}$/.test(this.formData.newPhone)) {
					uni.showToast({
						title: '请输入正确的手机号',
						icon: 'none'
					})
					return
				}

				// 开始倒计时
				this.countdown = 60
				this.codeButtonDisabled = true
				this.codeButtonText = `${this.countdown}秒`

				const timer = setInterval(() => {
					this.countdown--
					if (this.countdown > 0) {
						this.codeButtonText = `${this.countdown}秒`
					} else {
						clearInterval(timer)
						this.codeButtonText = '获取验证码'
						this.codeButtonDisabled = false
					}
				}, 1000)

				// 调用获取验证码接口
				uni.showToast({
					title: '验证码已发送',
					icon: 'success'
				})
			},
			submitForm() {
				// 表单验证
				if (!this.formData.oldPhone) {
					uni.showToast({
						title: '请输入旧手机号',
						icon: 'none'
					})
					return
				}

				if (!/^1[3-9]\d{9}$/.test(this.formData.oldPhone)) {
					uni.showToast({
						title: '请输入正确的旧手机号',
						icon: 'none'
					})
					return
				}

				if (!this.formData.newPhone) {
					uni.showToast({
						title: '请输入新手机号',
						icon: 'none'
					})
					return
				}

				if (!/^1[3-9]\d{9}$/.test(this.formData.newPhone)) {
					uni.showToast({
						title: '请输入正确的新手机号',
						icon: 'none'
					})
					return
				}

				if (this.formData.oldPhone === this.formData.newPhone) {
					uni.showToast({
						title: '新旧手机号不能相同',
						icon: 'none'
					})
					return
				}

				if (!this.formData.verifyCode) {
					uni.showToast({
						title: '请输入验证码',
						icon: 'none'
					})
					return
				}

				if (!/^\d{6}$/.test(this.formData.verifyCode)) {
					uni.showToast({
						title: '请输入6位验证码',
						icon: 'none'
					})
					return
				}

				// 提交表单
				console.log('提交修改手机号:', this.formData)
				uni.showToast({
					title: '修改成功',
					icon: 'success'
				})
				setTimeout(() => {
					uni.navigateBack()
				}, 1500)
			}
		}
	}
</script>

<style>
	.page-container {
		min-height: 100vh;
		background-color: #F7F6FA;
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
		padding: 20rpx;
		display: flex;
		flex-direction: column;
	}

	.form-container {
		background-color: #FFFFFF;
		border-radius: 20rpx;
		padding: 30rpx;
		margin-bottom: 20rpx;
	}

	.form-item {
		margin-bottom: 40rpx;
	}

	.form-item:last-child {
		margin-bottom: 0;
	}

	.form-label {
		font-weight: bold;
		font-size: 28rpx;
		color: #000000;
		display: block;
		margin-bottom: 20rpx;
	}

	.form-input {
		width: 100%;
		height: 88rpx;
		line-height: 88rpx;
		padding: 0 24rpx;
		background-color: #ffffff;
		border-radius: 20rpx;
		font-size: 28rpx;
		color: #000000;
		border: 1rpx solid rgba(0, 0, 0, 0.16);
		box-sizing: border-box;
	}

	.code-input-wrapper {
		position: relative;
		width: 100%;
	}

	.code-input {
		width: 100%;
		padding-right: 180rpx;
	}

	.code-btn {
		position: absolute;
		right: 8rpx;
		top: 50%;
		transform: translateY(-50%);
		width: 160rpx;
		height: 72rpx;
		line-height: 72rpx;
		font-weight: bold;
		font-size: 28rpx;
		color: #1D71DA;
		border: none;
		border-radius: 8rpx;
		font-size: 26rpx;
		padding: 0;
		white-space: nowrap;
		z-index: 10;
	}

	.code-btn.disabled {
		background-color: #CCCCCC;
		opacity: 0.6;
	}

	.code-btn:active:not(.disabled) {
		opacity: 0.8;
	}

	.submit-container {

		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		padding: 20rpx;
		background-color: #fff;
		border-top: 1rpx solid #f0f0f0;
		z-index: 999;


	}

	.submit-btn {
		width: 100%;
		height: 88rpx;
		background: #3D89E7;
		color: #FFFFFF;
		border: none;
		border-radius: 50rpx;
		font-size: 32rpx;
		font-weight: bold;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.submit-btn:active {
		opacity: 0.8;
	}
</style>