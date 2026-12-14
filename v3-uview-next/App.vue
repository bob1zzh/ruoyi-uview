<script>
	export default {
		// 全局数据
		globalData: {
			
		},
		
		onLaunch: function() {
			console.log('App Launch')
			// 应用启动时的初始化操作
		},
		onShow: function() {
			console.log('App Show')
		},
		onHide: function() {
			console.log('App Hide')
		}
	}
</script>

<style lang="scss">
	/*每个页面公共css */
	@import "@/uni_modules/uview-next/index.scss";
	@import "@/utils/eightysix.css";
</style>
