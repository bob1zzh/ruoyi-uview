import { defineConfig, loadEnv } from 'vite'
import path from 'path'
import createVitePlugins from './vite/plugins'

// ========== 配置区域 - 只需修改这里即可 ==========
const config = {
  // 页面标题
  title: '',
  // 后台首页左侧大标题，支持 \n 换行
  heroTitle: '',
  // 后端接口地址
  baseUrl: 'http://localhost:18021',
  // 开发环境配置
  development: {
    VITE_APP_ENV: 'development',
    VITE_APP_BASE_API: '/dev-api'
  },
  // 预发布环境配置
  staging: {
    VITE_APP_ENV: 'staging',
    VITE_APP_BASE_API: '/stage-api',
    VITE_BUILD_COMPRESS: 'gzip'
  },
  // 生产环境配置
  production: {
    VITE_APP_ENV: 'production',
    VITE_APP_BASE_API: '/prod-api',
    VITE_BUILD_COMPRESS: 'gzip'
  }
}
// ========== 配置区域结束 ==========

// https://vitejs.dev/config/
export default defineConfig(({ mode, command }) => {
  // 根据当前模式获取配置
  const envConfig = config[mode as keyof typeof config] || config.development
  
  // 构建环境变量对象
  const processEnvVars = {
    VITE_APP_TITLE: config.title,
    VITE_APP_HERO_TITLE: config.heroTitle,
    ...envConfig
  }
  
  // 将环境变量注入到 process.env
  Object.keys(processEnvVars).forEach(key => {
    process.env[key] = processEnvVars[key as keyof typeof processEnvVars]
  })
  
  // 模拟 loadEnv 的行为，创建一个 env 对象
  const env: Record<string, string> = {}
  Object.keys(processEnvVars).forEach(key => {
    env[key] = processEnvVars[key as keyof typeof processEnvVars]
  })
  
  const { VITE_APP_ENV, VITE_APP_BASE_API } = env
  
  return {
    // 部署生产环境和开发环境下的URL。
    // 默认情况下，vite 会假设你的应用是被部署在一个域名的根路径上
    // 例如 https://www.ruoyi.vip/。如果应用被部署在一个子路径上，你就需要用这个选项指定这个子路径。例如，如果你的应用被部署在 https://www.ruoyi.vip/admin/，则设置 baseUrl 为 /admin/。
    base: VITE_APP_ENV === 'production' ? '/' : '/',
    plugins: createVitePlugins(env, command === 'build'),
    resolve: {
      // https://cn.vitejs.dev/config/#resolve-alias
      alias: {
        // 设置路径
        '~': path.resolve(__dirname, './'),
        // 设置别名
        '@': path.resolve(__dirname, './src')
      },
      // https://cn.vitejs.dev/config/#resolve-extensions
      extensions: ['.mjs', '.js', '.ts', '.jsx', '.tsx', '.json', '.vue']
    },
    // 打包配置
    build: {
      // https://vite.dev/config/build-options.html
      sourcemap: command === 'build' ? false : 'inline',
      outDir: 'dist',
      assetsDir: 'assets',
      chunkSizeWarningLimit: 2000,
      rollupOptions: {
        output: {
          chunkFileNames: 'static/js/[name]-[hash].js',
          entryFileNames: 'static/js/[name]-[hash].js',
          assetFileNames: 'static/[ext]/[name]-[hash].[ext]'
        }
      }
    },
    // vite 相关配置
    server: {
      port: 81,
      host: true,
      open: true,
      proxy: {
        // https://cn.vitejs.dev/config/#server-proxy
        [VITE_APP_BASE_API]: {
          target: config.baseUrl,
          changeOrigin: true,
          rewrite: (p) => p.replace(new RegExp(`^${VITE_APP_BASE_API}`), '')
        },
         // springdoc proxy
        '^/v3/api-docs/(.*)': {
          target: config.baseUrl,
          changeOrigin: true,
        }
      }
    },
    css: {
      postcss: {
        plugins: [
          {
            postcssPlugin: 'internal:charset-removal',
            AtRule: {
              charset: (atRule: any) => {
                if (atRule.name === 'charset') {
                  atRule.remove()
                }
              }
            }
          }
        ]
      }
    }
  }
})
