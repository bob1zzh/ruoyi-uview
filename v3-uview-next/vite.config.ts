import { defineConfig } from 'vite'
import uni from '@dcloudio/vite-plugin-uni'

// ========== 配置区域 - 改域名 / 分享等只改这里 ==========
const appConfig = {
  /** 接口域名（末尾不要斜杠），上传与图片补全也用这个 */
  baseURL: 'yoururl',
  /** 请求超时（毫秒） */
  timeout: 10000,
  /** 默认分享标题（转发好友 / 朋友圈） */
  shareTitle: '',
  /** 默认分享图（本地 static 或完整 URL） */
  shareImage: '/static/logo.png',
  /** 分享路径兜底（取不到当前页时） */
  shareFallbackPath: '/pages/index/index',
  /** 高德 Web 服务 Key（逆地理、搜索等 REST；安全密钥勿放前端） */
  amapWebKey: ''
}
// ========== 配置区域结束 ==========

export default defineConfig({
  plugins: [uni()],
  define: {
    __APP_CONFIG__: JSON.stringify(appConfig)
  }
})
