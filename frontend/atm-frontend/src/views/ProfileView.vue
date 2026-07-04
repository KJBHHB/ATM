<template>
  <div class="profile">
    <h1>个人资料</h1>
    
    <div class="card">
      <div class="card-header">
        <h2>修改个人信息</h2>
      </div>
      <div class="card-body">
        <form @submit.prevent="updateProfile">
          <div class="form-group">
            <label for="username">用户名:</label>
            <input type="text" id="username" v-model="profileForm.username" required>
            <div class="hint">用户名必须为英文全称，不可重复且不能为中文</div>
          </div>
          
          <div class="form-group">
            <label for="realName">真实姓名:</label>
            <input type="text" id="realName" v-model="profileForm.realName" required>
          </div>
          
          <div class="form-group">
            <label for="cardNumber">卡号:</label>
            <input type="text" id="cardNumber" v-model="profileForm.cardNumber" required>
          </div>
          
          <div class="form-group">
            <label for="phone">电话:</label>
            <input type="text" id="phone" v-model="profileForm.phone" required>
          </div>
          
          <div class="form-group">
            <label for="originalPassword">原始密码:</label>
            <input type="password" id="originalPassword" v-model="profileForm.originalPassword" required>
          </div>
          
          <button type="submit" class="btn btn-primary">更新信息</button>
        </form>
        
        <div v-if="message" :class="['message', messageType]">
          {{ message }}
        </div>
      </div>
    </div>

    <!-- 修改密码部分 -->
    <div class="card">
      <div class="card-header">
        <h2>修改密码</h2>
      </div>
      <div class="card-body">
        <form @submit.prevent="changePassword">
          <div class="form-group">
            <label for="currentPassword">当前密码:</label>
            <input type="password" id="currentPassword" v-model="passwordForm.currentPassword" required>
          </div>
          
          <div class="form-group">
            <label for="newPassword">新密码:</label>
            <input type="password" id="newPassword" v-model="passwordForm.newPassword" required>
          </div>
          
          <div class="form-group">
            <label for="confirmPassword">确认新密码:</label>
            <input type="password" id="confirmPassword" v-model="passwordForm.confirmPassword" required>
          </div>
          
          <button type="submit" class="btn btn-primary">修改密码</button>
        </form>
        
        <div v-if="passwordMessage" :class="['message', passwordMessageType]">
          {{ passwordMessage }}
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import axios from 'axios'
import AuthService from '../services/authService'

const profileForm = ref({
  username: '',
  realName: '',
  cardNumber: '',
  phone: '',
  originalPassword: ''
})

const passwordForm = ref({
  currentPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const message = ref('')
const messageType = ref('')

const passwordMessage = ref('')
const passwordMessageType = ref('')

// 获取当前用户信息
const fetchCurrentUser = async () => {
  try {
    // 获取当前登录用户的信息
    const currentUser = AuthService.getCurrentUser()
    if (currentUser) {
      // 实际项目中应该通过API获取用户详细信息
      // 这里简化处理，直接使用用户名
      profileForm.value.username = currentUser.username || ''
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
}

const updateProfile = async () => {
  try {
    // 获取当前登录用户的ID
    const currentUser = AuthService.getCurrentUser();
    if (!currentUser || !currentUser.id) {
      message.value = '无法获取用户信息，请重新登录';
      messageType.value = 'error';
      return;
    }
    
    const response = await axios.put(`http://localhost:8080/api/users/profile/${currentUser.id}`, profileForm.value)
    
    if (response.data.success) {
      message.value = '个人信息更新成功'
      messageType.value = 'success'
    } else {
      message.value = response.data.message
      messageType.value = 'error'
    }
  } catch (error) {
    message.value = '更新失败，请重试'
    messageType.value = 'error'
    console.error('更新个人信息失败:', error)
  }
}

const changePassword = async () => {
  // 确认两次输入的新密码一致
  if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
    passwordMessage.value = '新密码和确认密码不一致'
    passwordMessageType.value = 'error'
    return
  }

  try {
    // 获取当前登录用户的ID
    const currentUser = AuthService.getCurrentUser()
    if (!currentUser || !currentUser.id) {
      passwordMessage.value = '无法获取用户信息，请重新登录'
      passwordMessageType.value = 'error'
      return
    }

    // 构造请求数据
    const requestData = {
      currentPassword: passwordForm.value.currentPassword,
      newPassword: passwordForm.value.newPassword
    }

    const response = await axios.put(`http://localhost:8080/api/users/password/${currentUser.id}`, requestData)
    
    if (response.data.success) {
      passwordMessage.value = '密码修改成功'
      passwordMessageType.value = 'success'
      
      // 清空密码表单
      passwordForm.value.currentPassword = ''
      passwordForm.value.newPassword = ''
      passwordForm.value.confirmPassword = ''
    } else {
      passwordMessage.value = response.data.message
      passwordMessageType.value = 'error'
    }
  } catch (error: any) {
    passwordMessage.value = error.response?.data?.message || '密码修改失败，请重试'
    passwordMessageType.value = 'error'
    console.error('修改密码失败:', error)
  }
}

onMounted(() => {
  fetchCurrentUser()
})
</script>

<style scoped>
.profile {
  max-width: 600px;
  margin: 0 auto;
}

.card {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  margin-bottom: 2rem;
  overflow: hidden;
}

.card-header {
  background-color: #f8f9fa;
  padding: 1rem;
  border-bottom: 1px solid #dee2e6;
}

.card-header h2 {
  margin: 0;
  color: #495057;
}

.card-body {
  padding: 1.5rem;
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
  padding: 0.375rem;
  border: 1px solid #ced4da;
  border-radius: 0.25rem;
}

.btn {
  padding: 0.375rem 0.75rem;
  border: none;
  border-radius: 0.25rem;
  cursor: pointer;
  font-weight: 500;
}

.btn-primary {
  background-color: #007bff;
  color: white;
}

.message {
  margin-top: 1rem;
  padding: 0.75rem;
  border-radius: 0.25rem;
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

.hint {
  font-size: 0.8rem;
  color: #6c757d;
  margin-top: 0.25rem;
}
</style>