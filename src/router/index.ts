import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.VITE_APP_BASE),
  scrollBehavior: () => ({ left: 0, top: 0 }),
  routes: [
    {
      path: '/',
      name: 'oauth2Index',
      redirect: '/login',
      children: [
        {
          path: '/login',
          name: 'login',
          component: () => import('@/views/login/index.vue'),
        },
        {
          path: '/sso/register',
          name: 'register',
          component: () => import('@/views/register/index.vue'),
        },
        {
          path: '/sso/confirm_access',
          name: 'confirm_access',
          component: () => import('@/views/oauth2/consent-page/index.vue'),
        },
      ],
    },
    {
      path: '/dashboard',
      name: 'dashboardIndex',
      component: () => import('@/layout/index.vue'),
      children: [
        {
          path: '/account',
          name: 'account',
          component: () => import('@/views/system/account/index.vue'),
          meta: { title: '账号设置' },
        },
        {
          path: '/login-log',
          name: 'loginLog',
          component: () => import('@/views/system/login-log/index.vue'),
          meta: { title: '登录日志' },
        },
        {
          path: '/applications',
          name: 'applications',
          component: () => import('@/views/system/applications/index.vue'),
          meta: { title: '第三方应用' },
        },
      ],
    },
  ],
})

export default router
