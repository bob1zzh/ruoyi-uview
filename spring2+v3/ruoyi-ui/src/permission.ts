import router from './router'
import { ElMessage } from 'element-plus'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'
import { getToken } from '@/utils/auth'
import { isHttp, isPathMatch } from '@/utils/validate'
import { isRelogin } from '@/utils/request'
import useUserStore from '@/store/modules/user'
import useLockStore from '@/store/modules/lock'
import useSettingsStore from '@/store/modules/settings'
import usePermissionStore from '@/store/modules/permission'

NProgress.configure({ showSpinner: false })

const whiteList = ['/login', '/register']

const isWhiteList = (path: string): boolean => {
  return whiteList.some((pattern: string) => isPathMatch(pattern, path))
}

router.beforeEach(async (to, from) => {
  NProgress.start()
  if (getToken()) {
    to.meta.title && useSettingsStore().setTitle(to.meta.title as string)
    const isLock = useLockStore().isLock
    if (to.path === '/login') {
      NProgress.done()
      return { path: '/' }
    }
    if (isWhiteList(to.path)) {
      return true
    }
    if (isLock && to.path !== '/lock') {
      NProgress.done()
      return { path: '/lock' }
    }
    if (!isLock && to.path === '/lock') {
      NProgress.done()
      return { path: '/' }
    }
    if (useUserStore().roles.length === 0) {
      isRelogin.show = true
      try {
        // 拉取user_info信息
        await useUserStore().getInfo()
        isRelogin.show = false
        // 根据roles权限生成可访问的路由
        await usePermissionStore().generateRoutes()
        // 重新导航到目标路由，确保动态路由已注册
        // 如果 to.path 是 /，则由于 constantRoutes 中的 redirect，会自动跳转到 /index
        return { ...to, replace: true }
      } catch (err) {
        console.error('Permission Error:', err)
        // 只有在明确是 401 或者 token 失效的情况下才自动登出
        if (err === '无效的会话，或者会话已过期，请重新登录。' || (err as any)?.code === 401) {
          await useUserStore().logOut()
          ElMessage.error(err as string)
          return { path: '/login' }
        }
        // 其他错误（如 500）只提示错误，不登出
        const errorMsg = typeof err === 'string' ? err : (err as any)?.message || '系统开小差了，请稍后再试'
        ElMessage.error(errorMsg)
        isRelogin.show = false
        NProgress.done()
        return false // 中止导航
      }
    }
    return true
  } else {
    // 没有token
    if (isWhiteList(to.path)) {
      // 在免登录白名单，直接进入
      return true
    }
    NProgress.done()
    return `/login?redirect=${encodeURIComponent(to.fullPath)}` // 否则全部重定向到登录页
  }
})

router.afterEach(() => {
  NProgress.done()
})
