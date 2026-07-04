import './assets/main.css'

import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import AuthService from './services/authService'

// 添加路由守卫，确保所有页面都需要登录
router.beforeEach((to, from, next) => {
  const user = AuthService.getCurrentUser()
  
  // 如果访问登录页且已登录，则跳转到首页
  if (to.path === '/login' && user) {
    next('/')
    return
  }
  
  // 除了登录页外，其他页面都需要登录
  if (to.path !== '/login' && !user) {
    next('/login')
    return
  }
  
  // 管理员权限检查
  if (['/users', '/atm-machines', '/transactions'].includes(to.path)) {
    if (!user || user.role !== 'ADMIN') {
      next('/login')
      return
    }
  }
  
  next()
})

const app = createApp(App)

app.use(router)

app.mount('#app')