import { createApp, ref } from 'vue'
import { createRouter, createWebHistory } from 'vue-router'
import App from './App.vue'
import Auth from './views/Auth.vue'
import { account } from './api/account'
import { session } from './api/http'
import './style.css'

const user = ref(null)
const router = createRouter({
  history: createWebHistory(),
  scrollBehavior: () => ({ top: 0 }),
  routes: [
    { path: '/login', component: Auth, meta: { guest: true, title: '登录' } },
    { path: '/register', component: Auth, meta: { guest: true, title: '注册' } },
    { path: '/equipment', component: () => import('./views/Catalog.vue'), meta: { title: '器材大厅' } },
    { path: '/categories', component: () => import('./views/Categories.vue'), meta: { title: '分类管理', admin: true } },
    { path: '/loans', component: () => import('./views/Loans.vue'), meta: { title: '借还记录' } },
    { path: '/users', component: () => import('./views/Users.vue'), meta: { title: '用户管理', admin: true } },
    { path: '/profile', component: () => import('./views/Profile.vue'), meta: { title: '个人资料' } },
    { path: '/:pathMatch(.*)*', redirect: '/' },
    { path: '/', redirect: '/equipment' }
  ]
})

router.beforeEach(async to => {
  if (session.read() && !user.value) {
    try { user.value = await account.current() } catch { session.clear() }
  }
  if (!user.value && !to.meta.guest) return '/login'
  if (user.value && (to.meta.guest || (to.meta.admin && user.value.role !== 1))) return '/'
  document.title = to.meta.title + ' · 借物所'
})
window.addEventListener('session-expired', () => {
  user.value = null
  if (!router.currentRoute.value.meta.guest) router.replace('/login')
})
createApp(App).provide('user', user).use(router).mount('#app')
