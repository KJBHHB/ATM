<template>
  <div class="atm-machine">
    <h1>ATM机管理</h1>
    
    <div class="actions">
      <button @click="showAddAtmModal = true" class="btn btn-primary">添加ATM机</button>
    </div>
    
    <div class="table-container">
      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>机器编号</th>
            <th>位置</th>
            <th>余额</th>
            <th>创建时间</th>
            <th>更新时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="machine in atmMachines" :key="machine.id">
            <td>{{ machine.id }}</td>
            <td>{{ machine.machineCode }}</td>
            <td>{{ machine.location }}</td>
            <td>¥{{ machine.balance }}</td>
            <td>{{ formatDate(machine.createdAt) }}</td>
            <td>{{ formatDate(machine.updatedAt) }}</td>
            <td>
              <button @click="editAtmMachine(machine)" class="btn btn-secondary">编辑</button>
              <button @click="deleteAtmMachine(machine.id)" class="btn btn-danger">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    
    <!-- 添加/编辑ATM机模态框 -->
    <div v-if="showAddAtmModal || showEditAtmModal" class="modal">
      <div class="modal-content">
        <span class="close" @click="closeModal">&times;</span>
        <h2>{{ showAddAtmModal ? '添加ATM机' : '编辑ATM机' }}</h2>
        
        <form @submit.prevent="saveAtmMachine">
          <div class="form-group">
            <label for="machineCode">机器编号:</label>
            <input type="text" id="machineCode" v-model="currentAtmMachine.machineCode" required>
          </div>
          
          <div class="form-group">
            <label for="location">位置:</label>
            <input type="text" id="location" v-model="currentAtmMachine.location" required>
          </div>
          
          <div class="form-group">
            <label for="balance">余额:</label>
            <input type="number" id="balance" v-model.number="currentAtmMachine.balance" step="0.01" required>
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
import { ref, onMounted, onUnmounted } from 'vue'
import axios from 'axios'

interface AtmMachine {
  id?: number
  machineCode: string
  location: string
  balance: number
  createdAt?: string
  updatedAt?: string
}

const atmMachines = ref<AtmMachine[]>([])
const showAddAtmModal = ref(false)
const showEditAtmModal = ref(false)
const currentAtmMachine = ref<AtmMachine>({
  machineCode: '',
  location: '',
  balance: 0
})

let refreshInterval: number | null = null

// 获取所有ATM机
const fetchAtmMachines = async () => {
  try {
    const response = await axios.get('http://localhost:8080/api/atm-machines')
    if (response.data.success) {
      atmMachines.value = response.data.data
    }
  } catch (error) {
    console.error('获取ATM机列表失败:', error)
  }
}

// 添加ATM机
const addAtmMachine = () => {
  showAddAtmModal.value = true
  currentAtmMachine.value = {
    machineCode: '',
    location: '',
    balance: 0
  }
}

// 编辑ATM机
const editAtmMachine = (machine: AtmMachine) => {
  showEditAtmModal.value = true
  currentAtmMachine.value = { ...machine }
}

// 保存ATM机（添加或更新）
const saveAtmMachine = async () => {
  try {
    let response
    if (showAddAtmModal.value) {
      // 添加ATM机
      response = await axios.post('http://localhost:8080/api/atm-machines', currentAtmMachine.value)
    } else {
      // 更新ATM机
      response = await axios.put(`http://localhost:8080/api/atm-machines/${currentAtmMachine.value.id}`, currentAtmMachine.value)
    }
    
    if (response.data.success) {
      closeModal()
      fetchAtmMachines()
      alert(showAddAtmModal.value ? 'ATM机添加成功' : 'ATM机更新成功')
    } else {
      alert(response.data.message)
    }
  } catch (error) {
    console.error('保存ATM机失败:', error)
    alert('操作失败，请重试')
  }
}

// 删除ATM机
const deleteAtmMachine = async (id: number | undefined) => {
  if (!id) return
  
  if (confirm('确定要删除这台ATM机吗？')) {
    try {
      const response = await axios.delete(`http://localhost:8080/api/atm-machines/${id}`)
      if (response.data.success) {
        fetchAtmMachines()
        alert('ATM机删除成功')
      } else {
        alert(response.data.message)
      }
    } catch (error) {
      console.error('删除ATM机失败:', error)
      alert('删除失败，请重试')
    }
  }
}

// 关闭模态框
const closeModal = () => {
  showAddAtmModal.value = false
  showEditAtmModal.value = false
}

// 格式化日期
const formatDate = (dateString: string | undefined) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN')
}

onMounted(() => {
  fetchAtmMachines()
  // 每5秒刷新一次ATM机列表，确保显示最新余额
  refreshInterval = window.setInterval(fetchAtmMachines, 5000)
})

onUnmounted(() => {
  // 组件卸载时清除定时器
  if (refreshInterval) {
    window.clearInterval(refreshInterval)
  }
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
</style>