<template>
	<view class="page-container">
		<u-navbar title="个人信息" :safeAreaInsetTop="true" :placeholder="true" :autoBack="true"
			titleStyle="font-size: 36rpx; color: #000; font-weight: bold;" bgColor="#F7F6FA">
		</u-navbar>
		<view class="content">
			<view class="info-section">
				<view class="info-list">
					<view class="info-item" @click="changeAvatar">
						<text class="info-label">头像</text>
						<view class="avatar-wrapper">
							<image class="avatar" :src="avatarDisplay" mode="aspectFill"></image>
							<u-icon name="arrow-right" color="#C7C7CC" size="16"></u-icon>
						</view>
					</view>
					<view class="info-item">
						<text class="info-label">昵称</text>
						<input
							class="info-input"
							v-model="form.nickname"
							placeholder="请输入昵称"
							placeholder-class="info-ph"
							maxlength="20"
						/>
					</view>
					<view class="info-item">
						<text class="info-label">ID</text>
						<text class="info-value">{{ form.id || '—' }}</text>
					</view>
					<view class="info-item info-item--last">
						<text class="info-label">手机号</text>
						<text class="info-value">{{ form.phone || '—' }}</text>
					</view>
				</view>
			</view>

			<view class="save-btn-container">
				<button class="save-btn" @click="saveInfo">
					<text class="save-btn-text">保存</text>
				</button>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				form: {
					id: '',
					avatar: '',
					nickname: '',
					phone: ''
				},
				avatarLocal: '',
				presetAvatar: ''
			}
		},
		computed: {
			avatarDisplay() {
				if (this.avatarLocal) return this.avatarLocal
				const a = String(this.form.avatar || '').trim()
				if (!a || a.indexOf('dicebear.com') !== -1 || a.indexOf('default-avatar') !== -1 || a.indexOf('/static/e.png') !== -1) {
					return this.presetAvatar || '/static/default-avatar.png'
				}
				return this.$tools.fixImage(this.form.avatar) || this.presetAvatar || '/static/default-avatar.png'
			}
		},
		onShow() {
			this.loadPresetAvatar()
			this.loadInfo()
		},
		methods: {
			async loadPresetAvatar() {
				try {
					const res = await this.$request.post('/api/config/miniAvatarInfo', {}, { loading: false, showError: false })
					if ((res.code === 0 || res.code === 200) && res.data && res.data.avatar) {
						this.presetAvatar = this.$tools.fixImage(res.data.avatar)
					}
				} catch (e) {}
			},
			async loadInfo() {
				const token = uni.getStorageSync('token')
				if (!token) {
					this.$tools.showToast('请先登录')
					setTimeout(() => this.$tools.goNext('/pages/login/login'), 400)
					return
				}
				try {
					const res = await this.$request.post('/api/auth/info', {}, { loading: false })
					if ((res.code === 0 || res.code === 200) && res.data) {
						this.form = {
							id: res.data.id || '',
							avatar: res.data.avatar || '',
							nickname: res.data.nickname || '',
							phone: res.data.phone || ''
						}
						try {
							uni.setStorageSync('userInfo', res.data)
						} catch (e) {}
					} else {
						this.$tools.showToast(res.msg || '获取资料失败')
					}
				} catch (e) {
					this.$tools.showToast('获取资料失败')
				}
			},
			changeAvatar() {
				uni.chooseImage({
					count: 1,
					sizeType: ['compressed'],
					sourceType: ['album', 'camera'],
					success: async (res) => {
						const path = res.tempFilePaths && res.tempFilePaths[0]
						if (!path) return
						this.avatarLocal = path
						const up = await this.$tools.upload(path)
						const url = (up && (up.url || up.fileName || (up.data && up.data.url))) || ''
						if ((up.code === 0 || up.code === 200) && url) {
							this.form.avatar = url
							this.avatarLocal = ''
							this.$tools.showToast(up.msg || '头像已上传')
						} else {
							this.avatarLocal = ''
							this.$tools.showToast(up.msg || '上传失败')
						}
					}
				})
			},
			async saveInfo() {
				const nickname = String(this.form.nickname || '').trim()
				if (!nickname) {
					this.$tools.showToast('请输入昵称')
					return
				}
				try {
					const res = await this.$request.post('/api/auth/updateProfile', {
						nickname,
						avatar: this.form.avatar || ''
					})
					if (res.code === 0 || res.code === 200) {
						if (res.data) {
							this.form.avatar = res.data.avatar || this.form.avatar
							this.form.nickname = res.data.nickname || nickname
							try {
								uni.setStorageSync('userInfo', res.data)
							} catch (e) {}
						}
						this.$tools.showToast(res.msg || '保存成功')
						setTimeout(() => uni.navigateBack(), 500)
					} else {
						this.$tools.showToast(res.msg || '保存失败')
					}
				} catch (e) {
					this.$tools.showToast('保存失败')
				}
			}
		}
	}
</script>

<style>
	.page-container {
		min-height: 100vh;
		background-color: #F7F6FA;
	}

	.content {
		padding: 20rpx;
	}

	.info-section {
		background: #fff;
		border-radius: 24rpx;
		overflow: hidden;
	}

	.info-item {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 32rpx 28rpx;
		border-bottom: 1rpx solid #f3f4f6;
	}

	.info-item--last {
		border-bottom: none;
	}

	.info-label {
		font-size: 30rpx;
		color: #111;
	}

	.info-value {
		font-size: 28rpx;
		color: #6b7280;
	}

	.info-input {
		flex: 1;
		text-align: right;
		font-size: 28rpx;
		color: #111;
		margin-left: 24rpx;
	}

	.info-ph {
		color: #c0c4cc;
	}

	.avatar-wrapper {
		display: flex;
		align-items: center;
		gap: 12rpx;
	}

	.avatar {
		width: 88rpx;
		height: 88rpx;
		border-radius: 50%;
		background: #f3f4f6;
	}

	.save-btn-container {
		margin-top: 48rpx;
		padding: 0 12rpx;
	}

	.save-btn {
		height: 88rpx;
		border-radius: 999rpx;
		background: #1E60BF;
		display: flex;
		align-items: center;
		justify-content: center;
		border: none;
	}

	.save-btn::after {
		border: none;
	}

	.save-btn-text {
		font-size: 30rpx;
		color: #fff;
		font-weight: 700;
	}
</style>
