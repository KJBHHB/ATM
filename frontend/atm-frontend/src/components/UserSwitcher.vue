<template>
  <div class="user-switcher">
    <div v-if="currentUser" class="user-info">
      <span>当前用户: {{ currentUser.username }} ({{ currentUser.role === 'ADMIN' ? '管理员' : '普通用户' }})</span>
      <button @click="logout" class="btn btn-outline">登出</button>
    </div>
    <div v-else class="login-prompt">
      <span>未登录</span>
      <RouterLink to="/login" class="btn btn-primary">登录</RouterLink>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import AuthService from '../services/authService'
import { RouterLink } from 'vue-router'

const router = useRouter()
const currentUser = ref<{ username: string; role: string } | null>(null)

const updateUserInfo = () => {
  currentUser.value = AuthService.getCurrentUser()
}

const logout = () => {
  AuthService.logout()
  currentUser.value = null
  router.push('/login')
}

onMounted(() => {
  updateUserInfo()
})

// 监听路由变化，更新用户信息
router.afterEach(() => {
  updateUserInfo()
})
</script>

<style scoped>
.user-switcher {
  display: flex;
  justify-content: flex-end;
  padding: 0.5rem 1rem;
  background-color: #f8f9fa;
  border-bottom: 1px solid #dee2e6;
}

.user-info, .login-prompt {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.btn {
  padding: 0.25rem 0.5rem;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  text-decoration: none;
  font-size: 0.9rem;
}

.btn-primary {
  background-color: #007bff;
  color: white;
}

.btn-outline {
  background-color: transparent;
  border: 1px solid #007bff;
  color: #007bff;
}
</style>