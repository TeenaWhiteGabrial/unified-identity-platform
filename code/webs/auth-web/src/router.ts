import { createRouter, createWebHashHistory } from 'vue-router'

const router = createRouter({
  history: createWebHashHistory(),
  routes: [
    { path: '/', redirect: '/apps' },
    { path: '/login', component: () => import('@/views/LoginView.vue') },
    { path: '/authorize', component: () => import('@/views/AuthorizeView.vue') },
    { path: '/authorize/callback', component: () => import('@/views/AuthorizeCallbackView.vue') },
    { path: '/apps', component: () => import('@/views/AppsView.vue') },
    { path: '/demo-app', component: () => import('@/views/DemoAppView.vue') },
    { path: '/profile', component: () => import('@/views/ProfileView.vue') },
  ],
})

router.beforeEach((to) => {
  const token = localStorage.getItem('auth_token')
  if (!token && !['/login', '/authorize', '/authorize/callback', '/demo-app'].includes(to.path)) {
    return '/login'
  }
  return true
})

export default router
