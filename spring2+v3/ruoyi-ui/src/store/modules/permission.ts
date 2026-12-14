import auth from '@/plugins/auth'
import router, { constantRoutes, dynamicRoutes } from '@/router'
import { getRouters } from '@/api/menu'
import { isHttp } from '@/utils/validate'
import Layout from '@/layout/index.vue'
import ParentView from '@/components/ParentView/index.vue'
import InnerLink from '@/layout/components/InnerLink/index.vue'

// 匹配views里面所有的.vue文件
const modules = import.meta.glob('./../../views/**/*.vue')

const usePermissionStore = defineStore(
  'permission',
  {
    state: () => ({
      routes: [] as any[],
      addRoutes: [] as any[],
      defaultRoutes: [] as any[],
      topbarRouters: [] as any[],
      sidebarRouters: [] as any[]
    }),
    actions: {
      setRoutes(routes: any[]) {
        this.addRoutes = routes
        this.routes = constantRoutes.concat(routes)
      },
      setDefaultRoutes(routes: any[]) {
        this.defaultRoutes = constantRoutes.concat(routes)
      },
      setTopbarRoutes(routes: any[]) {
        this.topbarRouters = routes
      },
      setSidebarRouters(routes: any[]) {
        this.sidebarRouters = routes
      },
      generateRoutes(roles?: any[]): Promise<any[]> {
        return new Promise(resolve => {
          // 向后端请求路由数据
          getRouters().then(res => {
            const sdata = JSON.parse(JSON.stringify(res.data))
            const rdata = JSON.parse(JSON.stringify(res.data))
            const defaultData = JSON.parse(JSON.stringify(res.data))
            const sidebarRoutes = filterAsyncRouter(sdata)
            const rewriteRoutes = filterAsyncRouter(rdata, false, true)
            const defaultRoutes = filterAsyncRouter(defaultData)
            const asyncRoutes = filterDynamicRoutes(dynamicRoutes)
            asyncRoutes.forEach(route => {
              router.addRoute(route)
            })
            rewriteRoutes.forEach(route => {
              router.addRoute(route)
            })
            // 添加 404 路由到最后，防止在动态路由未加载完成前就被匹配到 404
            router.addRoute({ path: '/:pathMatch(.*)*', component: () => import('@/views/error/404.vue'), hidden: true })
            this.setRoutes(rewriteRoutes)
            this.setSidebarRouters(constantRoutes.concat(sidebarRoutes))
            this.setDefaultRoutes(sidebarRoutes)
            this.setTopbarRoutes(defaultRoutes)
            resolve(rewriteRoutes)
          })
        })
      }
    }
  })

// 遍历后台传来的路由字符串，转换为组件对象
function filterAsyncRouter(asyncRouterMap: any[], lastRouter: any = false, type = false) {
  return asyncRouterMap.filter(route => {
    if (type && route.children) {
      route.children = filterChildren(route.children, route)
    }
    if (route.component) {
      // Layout ParentView 组件特殊处理
      if (route.component === 'Layout') {
        route.component = Layout
      } else if (route.component === 'ParentView') {
        route.component = ParentView
      } else if (route.component === 'InnerLink') {
        route.component = InnerLink
      } else {
        const component = loadView(route.component)
        if (component) {
          route.component = component
        } else {
          // 如果组件不存在，则指向 404 或者一个提示页面，避免路由报错
          console.warn(`组件 ${route.component} 不存在，已指向 404`)
          route.component = () => import('@/views/error/404.vue')
        }
      }
    }
    // 确保路径以 / 开头，且正确处理嵌套路径
    if (lastRouter && route.path && !isHttp(route.path)) {
      const parentPath = lastRouter.path.startsWith('/') ? lastRouter.path : '/' + lastRouter.path
      const childPath = route.path.startsWith('/') ? route.path.substring(1) : route.path
      route.path = parentPath + (parentPath.endsWith('/') ? '' : '/') + childPath
    } else if (route.path && !isHttp(route.path) && !route.path.startsWith('/')) {
      route.path = '/' + route.path
    }

    if (route.children != null && route.children && route.children.length) {
      route.children = filterAsyncRouter(route.children, route, type)
    } else {
      delete route['children']
      delete route['redirect']
    }
    return true
  })
}

function filterChildren(childrenMap: any[], lastRouter: any = false) {
  var children: any[] = []
  childrenMap.forEach(el => {
    if (lastRouter && el.path && !isHttp(el.path)) {
      const parentPath = lastRouter.path.startsWith('/') ? lastRouter.path : '/' + lastRouter.path
      const childPath = el.path.startsWith('/') ? el.path.substring(1) : el.path
      el.path = parentPath + (parentPath.endsWith('/') ? '' : '/') + childPath
    }
    if (el.children && el.children.length && el.component === 'ParentView') {
      children = children.concat(filterChildren(el.children, el))
    } else {
      children.push(el)
    }
  })
  return children
}

// 动态路由遍历，验证是否具备权限
export function filterDynamicRoutes(routes: any[]): any[] {
  const res: any[] = []
  routes.forEach(route => {
    if (route.permissions) {
      if (auth.hasPermiOr(route.permissions)) {
        res.push(route)
      }
    } else if (route.roles) {
      if (auth.hasRoleOr(route.roles)) {
        res.push(route)
      }
    }
  })
  return res
}

export const loadView = (view: string): any => {
  let res
  for (const path in modules) {
    const dir = path.split('views/')[1].split('.vue')[0]
    if (dir === view || dir === view.replace(/^\//, '')) {
      res = () => modules[path]()
      break
    }
  }
  return res
}

export default usePermissionStore
