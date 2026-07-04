<template>
  <div class="user-management">
    <h1>用户管理</h1>
    
    <div class="actions">
      <button @click="showAddUserModal = true" class="btn btn-primary">添加用户</button>
    </div>
    
    <div class="table-container">
      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>用户名</th>
            <th>真实姓名</th>
            <th>卡号</th>
            <th>电话</th>
            <th>角色</th>
            <th>创建时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="user in users" :key="user.id">
            <td>{{ user.id }}</td>
            <td>{{ user.username }}</td>
            <td>{{ user.realName }}</td>
            <td>{{ user.cardNumber }}</td>
            <td>{{ user.phone }}</td>
            <td>{{ user.role === 'ADMIN' ? '管理员' : '普通用户' }}</td>
            <td>{{ formatDate(user.createdAt) }}</td>
            <td>
              <button @click="editUser(user)" class="btn btn-secondary">编辑</button>
              <button v-if="user.username !== 'admin'" @click="deleteUser(user.id)" class="btn btn-danger">删除</button>
              <span v-else>不可删除</span>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    
    <!-- 添加/编辑用户模态框 -->
    <div v-if="showAddUserModal || showEditUserModal" class="modal">
      <div class="modal-content">
        <span class="close" @click="closeModal">&times;</span>
        <h2>{{ showAddUserModal ? '添加用户' : '编辑用户' }}</h2>
        
        <form @submit.prevent="saveUser">
          <div class="form-group">
            <label for="username">用户名:</label>
            <input type="text" id="username" v-model="currentUser.username" required>
            <div class="hint">用户名必须为英文全称，不可重复且不能为中文</div>
          </div>
          
          <div class="form-group">
            <label for="realName">真实姓名:</label>
            <input type="text" id="realName" v-model="currentUser.realName" required>
          </div>
          
          <div class="form-group">
            <label for="cardNumber">卡号:</label>
            <input type="text" id="cardNumber" v-model="currentUser.cardNumber" required>
          </div>
          
          <div class="form-group">
            <label for="phone">电话:</label>
            <input type="text" id="phone" v-model="currentUser.phone" required>
          </div>
          
          <div v-if="showEditUserModal" class="form-group">
            <label for="password">原密码:</label>
            <input type="password" id="password" v-model="originalPassword" required>
          </div>
          
          <div class="form-actions">
            <button type="submit" class="btn btn-primary">保存</button>
            <button type="button" class="btn btn-secondary" @click="closeModal">取消</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import axios from 'axios'
import AuthService from '../services/authService'

interface User {
  id?: number
  username: string
  realName: string
  cardNumber: string
  phone: string
  role?: string
  createdAt?: string
}

const users = ref<User[]>([])
const showAddUserModal = ref(false)
const showEditUserModal = ref(false)
const currentUser = ref<User>({
  username: '',
  realName: '',
  cardNumber: '',
  phone: ''
})
const originalPassword = ref('')

// 获取所有用户
const fetchUsers = async () => {
  try {
    const response = await axios.get('http://localhost:8080/api/users')
    if (response.data.success) {
      users.value = response.data.data
    }
  } catch (error) {
    console.error('获取用户列表失败:', error)
  }
}

// 添加用户
const addUser = () => {
  showAddUserModal.value = true
  currentUser.value = {
    username: '',
    realName: '',
    cardNumber: '',
    phone: ''
  }
}

// 编辑用户
const editUser = (user: User) => {
  showEditUserModal.value = true
  currentUser.value = { ...user }
}

// 保存用户（添加或更新）
const saveUser = async () => {
  try {
    let response
    if (showAddUserModal.value) {
      // 添加用户
      response = await axios.post('http://localhost:8080/api/users', currentUser.value)
    } else {
      // 更新用户（管理员直接更新）
      response = await axios.put(`http://localhost:8080/api/users/${currentUser.value.id}`, currentUser.value)
    }
    
    if (response.data.success) {
      closeModal()
      fetchUsers()
      alert(showAddUserModal.value ? '用户添加成功，默认密码为123456' : '用户更新成功')
    } else {
      alert(response.data.message)
    }
  } catch (error) {
    console.error('保存用户失败:', error)
    alert('操作失败，请重试')
  }
}

// 删除用户
const deleteUser = async (id: number | undefined) => {
  if (!id) return
  
  if (confirm('确定要删除这个用户吗？')) {
    try {
      const response = await axios.delete(`http://localhost:8080/api/users/${id}`)
      if (response.data.success) {
        fetchUsers()
        alert('用户删除成功')
      } else {
        alert(response.data.message)
      }
    } catch (error) {
      console.error('删除用户失败:', error)
      alert('删除失败，请重试')
    }
  }
}

// 关闭模态框
const closeModal = () => {
  showAddUserModal.value = false
  showEditUserModal.value = false
  originalPassword.value = ''
}

// 格式化日期
const formatDate = (dateString: string | undefined) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN')
}

onMounted(() => {
  fetchUsers()
})
</script>

<style scoped>
.actions {
  margin-bottom: 1rem;
}

.table-container {
  overflow-x: auto;
}

table {
  width: 100%;
  border-collapse: collapse;
  margin-bottom: 1rem;
}

th, td {
  padding: 0.75rem;
  text-align: left;
  border-bottom: 1px solid #ddd;
}

th {
  background-color: #f8f9fa;
}

.btn {
  padding: 0.375rem 0.75rem;
  border: none;
  border-radius: 0.25rem;
  cursor: pointer;
  margin-right: 0.5rem;
}

.btn-primary {
  background-color: #007bff;
  color: white;
}

.btn-secondary {
  background-color: #6c757d;
  color: white;
}

.btn-danger {
  background-color: #dc3545;
  color: white;
}

.modal {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
}

.modal-content {
  background-color: white;
  padding: 2rem;
  border-radius: 0.5rem;
  width: 90%;
  max-width: 500px;
  position: relative;
}

.close {
  position: absolute;
  top: 1rem;
  right: 1rem;
  font-size: 1.5rem;
  cursor: pointer;
}

.form-group {
  margin-bottom: 1rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
}

.form-group input {
  width: 100%;
  padding: 0.375rem;
  border: 1px solid #ced4da;
  border-radius: 0.25rem;
}

.form-actions {
  margin-top: 1.5rem;
  text-align: right;
}

.hint {
  font-size: 0.8rem;
  color: #6c757d;
  margin-top: 0.25rem;
}
</style>