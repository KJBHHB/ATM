<template>
  <div class="home">
    <h1>ATM机信息管理系统</h1>
    <p>欢迎使用ATM机信息管理系统</p>
    
    <div class="features">
      <div class="feature-card">
        <h3>ATM操作</h3>
        <p>进行存款、取款等ATM操作</p>
        <RouterLink to="/atm-operation" class="btn btn-primary">进入</RouterLink>
      </div>
      
      <div v-if="userRole === 'ADMIN'" class="feature-card">
        <h3>用户管理</h3>
        <p>管理ATM系统的用户信息，包括增删改查操作</p>
        <RouterLink to="/users" class="btn btn-primary">进入</RouterLink>
      </div>
      
      <div v-if="userRole === 'ADMIN'" class="feature-card">
        <h3>ATM机维护</h3>
        <p>维护ATM机信息，监控机器状态和余额</p>
        <RouterLink to="/atm-machines" class="btn btn-primary">进入</RouterLink>
      </div>
      
      <div v-if="userRole === 'ADMIN'" class="feature-card">
        <h3>交易记录</h3>
        <p>查看所有交易记录和流水信息</p>
        <RouterLink to="/transactions" class="btn btn-primary">进入</RouterLink>
      </div>
      
      <div v-if="userRole === 'USER'" class="feature-card">
        <h3>个人资料</h3>
        <p>查看和修改个人信息</p>
        <RouterLink to="/profile" class="btn btn-primary">进入</RouterLink>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { RouterLink } from 'vue-router'
import { ref, onMounted } from 'vue'
import AuthService from '../services/authService'

const userRole = ref<string | null>(null)

onMounted(() => {
  const user = AuthService.getCurrentUser()
  userRole.value = user ? user.role : null
})
</script>

<style scoped>
.home {
  text-align: center;
}

.features {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 2rem;
  margin-top: 2rem;
}

.feature-card {
  padding: 1.5rem;
  border: 1px solid #ddd;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.feature-card h3 {
  color: #007bff;
  margin-bottom: 1rem;
}

.btn {
  padding: 0.5rem 1rem;
  border: none;
  border-radius: 4px;
  text-decoration: none;
  display: inline-block;
  margin-top: 1rem;
}

.btn-primary {
  background-color: #007bff;
  color: white;
}
</style>