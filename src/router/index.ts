import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.VITE_APP_BASE),
  scrollBehavior: () => ({ left: 0, top: 0 }),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/login/index.vue'),
      meta: { title: '登录' },
    },
    {
      path: '/sso/register',
      name: 'register',
      component: () => import('@/views/register/index.vue'),
      meta: { title: '注册' },
    },
    {
      path: '/sso/confirm_access',
      name: 'confirm_access',
      component: () => import('@/views/oauth2/consent-page/index.vue'),
      meta: { title: '授权确认' },
    },
    {
      path: '/',
      redirect: '/applications',
      name: 'dashboardIndex',
      component: () => import('@/layout/index.vue'),
      children: [
        {
          path: '/applications',
          name: 'applications',
          component: () => import('@/views/system/applications/index.vue'),
          meta: { title: '我的应用' },
        },
        {
          path: 'account',
          name: 'account',
          component: () => import('@/views/system/account/index.vue'),
          meta: { title: '账号设置' },
        },
        {
          path: 'login-log',
          name: 'loginLog',
          component: () => import('@/views/system/login-log/index.vue'),
          meta: { title: '登录日志' },
        },
        {
          path: 'password',
          name: 'password',
          component: () => import('@/views/system/password/index.vue'),
          meta: { title: '密码' },
        },
        {
          path: 'social',
          name: 'social',
          component: () => import('@/views/system/social/index.vue'),
          meta: { title: '社交关联' },
        },
        {
          path: 'profile',
          name: 'profile',
          component: () => import('@/views/system/profile/index.vue'),
          meta: { title: '我的资料' },
        },
      ],
    },
    {
      path: '/:pathMatch(.*)*',
      name: 'notFound',
      component: () => import('@/views/error/404/index.vue'),
      meta: { title: '页面不存在' },
    },
  ],
})

export default router
