<script setup lang="ts">
import { RouterLink, RouterView, useRoute } from 'vue-router'
import UserSwitcher from './components/UserSwitcher.vue'
import { ref, onMounted, computed } from 'vue'
import AuthService from './services/authService'

const route = useRoute()

const userRole = ref<string | null>(null)

const updateRole = () => {
  const user = AuthService.getCurrentUser()
  userRole.value = user ? user.role : null
}

// 判断是否为登录页面
const isLoginPage = computed(() => {
  return route.path === '/login'
})

onMounted(() => {
  updateRole()
})

// 监听路由变化更新角色
window.addEventListener('storage', () => {
  updateRole()
})
</script>

<template>
  <UserSwitcher />
  
  <header v-if="!isLoginPage">
    <nav>
      <RouterLink to="/">首页</RouterLink>
      <template v-if="userRole === 'ADMIN'">
        <RouterLink to="/users">用户管理</RouterLink>
        <RouterLink to="/atm-machines">ATM机管理</RouterLink>
        <RouterLink to="/transactions">交易记录</RouterLink>
      </template>
      <RouterLink to="/atm-operation">ATM操作</RouterLink>
      <RouterLink to="/profile" v-if="userRole === 'USER'">个人资料</RouterLink>
    </nav>
  </header>

  <main>
    <RouterView />
  </main>
</template>

<style scoped>
header {
  padding: 1rem;
  background-color: #f5f5f5;
}

nav {
  display: flex;
  gap: 1rem;
  flex-wrap: wrap;
}

nav a {
  text-decoration: none;
  color: #333;
  padding: 0.5rem 1rem;
  border-radius: 4px;
}

nav a.router-link-exact-active {
  background-color: #007bff;
  color: white;
}

main {
  padding: 1rem;
}
</style>