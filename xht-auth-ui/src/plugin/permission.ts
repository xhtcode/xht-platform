import router from '@/router/index'
import type { RouteLocationNormalized } from 'vue-router'
import { useUserStore } from '@/stores/modules/user.store'

/** 无需登录即可访问的白名单路由 */
const whiteList = ['/login', '/idp/register']

/** 会话校验标记：每次应用加载（页面刷新）后首次进入业务页时校验一次，避免每次路由跳转都请求后端 */
let sessionChecked = false

export function setupPermission() {
  router.beforeEach(async (to: RouteLocationNormalized): Promise<any> => {
    const userStore = useUserStore()
    // 白名单路由（登录页/注册页）：任意登录状态均可访问，不做会话校验
    if (whiteList.includes(to.path)) {
      // 已登录用户访问登录页/注册页时跳首页（我的应用），避免重复登录
      if (userStore.loginStatus) {
        return '/'
      }
      return true
    }
    // 业务路由：未登录用户跳转登录页
    if (!userStore.loginStatus) {
      return '/login'
    }
    // 业务路由且本地标记已登录：本地标记不代表后端会话仍有效（如服务端 session 已过期）。
    // 页面刷新后首次进入业务页时，调用 /token/info 校验会话，失效则清除登录态并跳回登录页；
    // userInfo 为空说明尚未拉取（如退出后在同一 SPA 内重新登录），同样需要重新拉取
    if (!sessionChecked || !userStore.userInfo) {
      sessionChecked = true
      const sessionValid = await userStore.fetchUserInfo().catch(() => false)
      if (!sessionValid) {
        userStore.changeLoginStatus(false)
        return '/login'
      }
    }
    return true
  })
  router.afterEach((to: RouteLocationNormalized) => {
    document.title = (to.meta.title as string) || '小糊涂统一身份认证'
  })
}
