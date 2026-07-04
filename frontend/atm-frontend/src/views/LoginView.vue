<template>
  <div class="login">
    <div class="login-card">
      <h1 v-if="!isRegister">ATM系统登录</h1>
      <h1 v-else>用户注册</h1>
      
      <!-- 登录表单 -->
      <form v-if="!isRegister" @submit.prevent="login">
        <div class="form-group">
          <label for="username">用户名:</label>
          <input type="text" id="username" v-model="loginForm.username" required>
        </div>
        
        <div class="form-group">
          <label for="password">密码:</label>
          <input type="password" id="password" v-model="loginForm.password" required>
        </div>
        
        <button type="submit" class="btn btn-primary">登录</button>
      </form>
      
      <!-- 注册表单 -->
      <form v-else @submit.prevent="register">
        <div class="form-group">
          <label for="reg-username">用户名:</label>
          <input type="text" id="reg-username" v-model="registerForm.username" required>
          <div class="hint">用户名必须为英文全称，不可重复且不能为中文</div>
        </div>
        
        <div class="form-group">
          <label for="reg-realName">真实姓名:</label>
          <input type="text" id="reg-realName" v-model="registerForm.realName" required>
        </div>
        
        <div class="form-group">
          <label for="reg-cardNumber">卡号:</label>
          <input type="text" id="reg-cardNumber" v-model="registerForm.cardNumber" required>
        </div>
        
        <div class="form-group">
          <label for="reg-phone">电话:</label>
          <input type="text" id="reg-phone" v-model="registerForm.phone" required>
        </div>
        
        <button type="submit" class="btn btn-primary">注册</button>
      </form>
      
      <div class="form-footer">
        <button v-if="!isRegister" @click="isRegister = true" class="btn btn-link">没有账户？点击注册</button>
        <button v-else @click="isRegister = false" class="btn btn-link">已有账户？点击登录</button>
      </div>
      
      <div v-if="message" :class="['message', messageType]">
        {{ message }}
      </div>
      
      <div v-if="errorMessage" class="error-message">
        {{ errorMessage }}
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import AuthService from '../services/authService'
import axios from 'axios'

const router = useRouter()
const isRegister = ref(false)

const loginForm = ref({
  username: '',
  password: ''
})

const registerForm = ref({
  username: '',
  realName: '',
  cardNumber: '',
  phone: ''
})

const errorMessage = ref('')
const message = ref('')
const messageType = ref('') // 'success' 或 'error'

const showMessage = (text: string, type: string) => {
  message.value = text
  messageType.value = type
  setTimeout(() => {
    message.value = ''
  }, 3000)
}

const login = async () => {
  try {
    const response = await axios.post('http://localhost:8080/api/users/login', {
      username: loginForm.value.username,
      password: loginForm.value.password
    })
    
    if (response.data.success) {
      // 保存用户信息到本地存储
      AuthService.setCurrentUser(response.data.data)
      const user = response.data.data
      
      // 根据用户角色跳转到不同页面
      if (user.role === 'ADMIN') {
        router.push('/users')
      } else {
        router.push('/atm-operation')
      }
    } else {
      errorMessage.value = response.data.message
    }
  } catch (error: any) {
    errorMessage.value = error.response?.data?.message || '登录失败'
  }
}

const register = async () => {
  try {
    const response = await axios.post('http://localhost:8080/api/users/register', registerForm.value)
    
    if (response.data.success) {
      showMessage('注册成功！默认密码为123456，请登录后及时修改密码。', 'success')
      // 清空注册表单
      registerForm.value = {
        username: '',
        realName: '',
        cardNumber: '',
        phone: ''
      }
      // 切换回登录表单
      isRegister.value = false
    } else {
      showMessage(response.data.message, 'error')
    }
  } catch (error: any) {
    showMessage(error.response?.data?.message || '注册失败', 'error')
  }
}
</script>

<style scoped>
.login {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 80vh;
}

.login-card {
  background: white;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.1);
  width: 100%;
  max-width: 400px;
}

.login-card h1 {
  text-align: center;
  margin-bottom: 1.5rem;
  color: #333;
}

.form-group {
  margin-bottom: 1rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: bold;
}

.form-group input {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
}

.btn {
  width: 100%;
  padding: 0.75rem;
  border: none;
  border-radius: 4px;
  font-size: 1rem;
  cursor: pointer;
  margin-top: 1rem;
}

.btn-primary {
  background-color: #007bff;
  color: white;
}

.btn-primary:hover {
  background-color: #0069d9;
}

.admin-login-info {
  margin-top: 1rem;
  padding: 1rem;
  background-color: #f8f9fa;
  border-radius: 4px;
  text-align: center;
  font-size: 0.9rem;
  color: #6c757d;
}

.error-message {
  color: #dc3545;
  margin-top: 1rem;
  text-align: center;
}

.form-footer {
  margin-top: 1rem;
  text-align: center;
}

.btn-link {
  background: none;
  border: none;
  color: #007bff;
  cursor: pointer;
  text-decoration: underline;
  padding: 0;
}

.btn-link:hover {
  color: #0056b3;
}

.hint {
  font-size: 0.8rem;
  color: #6c757d;
  margin-top: 0.25rem;
}

.message {
  margin-top: 1rem;
  padding: 0.75rem;
  border-radius: 4px;
  text-align: center;
}

.message.success {
  background-color: #d4edda;
  color: #155724;
  border: 1px solid #c3e6cb;
}

.message.error {
  background-color: #f8d7da;
  color: #721c24;
  border: 1px solid #f5c6cb;
}
</style>