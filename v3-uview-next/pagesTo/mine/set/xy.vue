<template>
	<view class="about-us-container">
		<u-navbar :title="navTitle" :safeAreaInsetTop="true" :placeholder="true" :autoBack="true" :border="false"
			bgColor="#FFFFFF"
			titleStyle="font-size: 36rpx; color: #000; font-weight: bold;" leftIconColor="#000">
		</u-navbar>
		<view class="content">
			<view class="content-area">
				<view v-if="loading" class="loading-state">
					<u-loading-icon mode="circle" color="#D67F12" size="40"></u-loading-icon>
					<text class="loading-text">加载中...</text>
				</view>
				<view v-else class="agreement-content">
					<rich-text :nodes="agreementContent || '暂无协议内容'" class="agreement-rich-text"></rich-text>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				id: '', // 1用户协议 2隐私协议 3关于我们
				agreementContent: '',
				loading: false
			}
		},
		computed: {
			navTitle() {
				const map = { '1': '用户协议', '2': '隐私协议', '3': '关于我们' }
				return map[String(this.id)] || '协议'
			}
		},
		onLoad(e) {
			// 兼容 id / type 两种参数
			this.id = String((e && (e.id || e.type)) || '')
			this.loadContent()
		},
		methods: {
			async loadContent() {
				if (!this.id) {
					this.agreementContent = '参数错误'
					return
				}
				this.loading = true
				try {
					const res = await this.$request.post('/api/config/configInfo', {
						id: Number(this.id)
					}, { loading: false })
					if ((res.code === 0 || res.code === 200) && res.data) {
						this.agreementContent = res.data.content || '暂无内容'
					} else {
						this.agreementContent = (res && res.msg) || '暂无内容'
					}
				} catch (e) {
					this.agreementContent = '获取内容失败，请稍后重试'
				} finally {
					this.loading = false
				}
			}
		}
	}
</script>

<style lang="scss" scoped>
.about-us-container {
	min-height: 100vh;
	background-color: #FFFFFF;
}

.content {
	padding: 20rpx;
}

.content-area {
	background-color: #FFFFFF;
	padding: 30rpx;
}

.agreement-content {
	display: flex;
	flex-direction: column;
}

.agreement-rich-text {
	font-size: 28rpx;
	color: #000000;
	line-height: 1.6;
	text-align: left;
}

.loading-state {
	display: flex;
	flex-direction: column;
	justify-content: center;
	align-items: center;
	padding: 100rpx 0;
}

.loading-text {
	font-size: 28rpx;
	color: #D67F12;
	margin-top: 20rpx;
}
</style>
