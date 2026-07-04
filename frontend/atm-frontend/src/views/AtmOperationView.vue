<template>
  <div class="atm-operation">
    <h1>ATM操作</h1>
    
    <div class="card">
      <div class="card-header">
        <h2>账户信息</h2>
      </div>
      <div class="card-body">
        <div class="form-group">
          <label for="cardNumber">卡号:</label>
          <input type="text" id="cardNumber" v-model="cardNumber" placeholder="请输入卡号">
          <button @click="checkBalance" class="btn btn-primary">查询余额</button>
        </div>
        
        <div v-if="accountInfo" class="account-info">
          <p><strong>卡号:</strong> {{ accountInfo.cardNumber }}</p>
          <p><strong>余额:</strong> ¥{{ accountInfo.balance }}</p>
        </div>
      </div>
    </div>
    
    <div class="card">
      <div class="card-header">
        <h2>ATM操作</h2>
      </div>
      <div class="card-body">
        <div class="form-group">
          <label for="atmMachineCode">ATM机编号:</label>
          <select id="atmMachineCode" v-model="atmMachineCode">
            <option value="">请选择ATM机</option>
            <option v-for="machine in atmMachines" :key="machine.id" :value="machine.machineCode">
              {{ machine.machineCode }} - {{ machine.location }}
            </option>
          </select>
        </div>
        
        <div class="operations">
          <div class="operation">
            <h3>存款</h3>
            <div class="form-group">
              <label for="depositAmount">存款金额:</label>
              <input type="number" id="depositAmount" v-model.number="depositAmount" step="0.01" min="0">
              <button @click="deposit" class="btn btn-success">存款</button>
            </div>
          </div>
          
          <div class="operation">
            <h3>取款</h3>
            <div class="form-group">
              <label for="withdrawAmount">取款金额:</label>
              <input type="number" id="withdrawAmount" v-model.number="withdrawAmount" step="0.01" min="0">
              <button @click="withdraw" class="btn btn-warning">取款</button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import axios from 'axios'
import AuthService from '../services/authService'

interface Account {
  id: number
  cardNumber: string
  balance: number
}

interface AtmMachine {
  id: number
  machineCode: string
  location: string
  balance: number
}

const cardNumber = ref('')
const atmMachineCode = ref('')
const depositAmount = ref(0)
const withdrawAmount = ref(0)
const accountInfo = ref<Account | null>(null)
const atmMachines = ref<AtmMachine[]>([])

// 创建带权限头的axios实例
const apiClient = axios.create({
  baseURL: 'http://localhost:8080/api'
});

// 添加请求拦截器
apiClient.interceptors.request.use(config => {
  const user = AuthService.getCurrentUser();
  if (user && user.role === 'ADMIN') {
    config.headers['X-User-Role'] = 'ADMIN';
  }
  return config;
});

// 获取ATM机列表
const fetchAtmMachines = async () => {
  try {
    const response = await apiClient.get('/atm-machines')
    if (response.data.success) {
      atmMachines.value = response.data.data
    }
  } catch (error) {
    console.error('获取ATM机列表失败:', error)
  }
}

// 查询余额
const checkBalance = async () => {
  if (!cardNumber.value) {
    alert('请输入卡号')
    return
  }
  
  try {
    const response = await apiClient.get(`/accounts/balance/${cardNumber.value}`)
    if (response.data.success) {
      accountInfo.value = response.data.data
    } else {
      alert(response.data.message)
    }
  } catch (error) {
    console.error('查询余额失败:', error)
    alert('查询余额失败')
  }
}

// 存款
const deposit = async () => {
  if (!cardNumber.value) {
    alert('请输入卡号')
    return
  }
  
  if (!atmMachineCode.value) {
    alert('请选择ATM机')
    return
  }
  
  if (depositAmount.value <= 0) {
    alert('请输入有效的存款金额')
    return
  }
  
  try {
    const response = await apiClient.post('/accounts/deposit', null, {
      params: {
        cardNumber: cardNumber.value,
        amount: depositAmount.value,
        atmMachineCode: atmMachineCode.value
      }
    })
    
    if (response.data.success) {
      alert('存款成功')
      // 更新余额显示
      checkBalance()
      // 重置金额
      depositAmount.value = 0
    } else {
      alert(response.data.message)
    }
  } catch (error) {
    console.error('存款失败:', error)
    alert('存款失败')
  }
}

// 取款
const withdraw = async () => {
  if (!cardNumber.value) {
    alert('请输入卡号')
    return
  }
  
  if (!atmMachineCode.value) {
    alert('请选择ATM机')
    return
  }
  
  if (withdrawAmount.value <= 0) {
    alert('请输入有效的取款金额')
    return
  }
  
  try {
    const response = await apiClient.post('/accounts/withdraw', null, {
      params: {
        cardNumber: cardNumber.value,
        amount: withdrawAmount.value,
        atmMachineCode: atmMachineCode.value
      }
    })
    
    if (response.data.success) {
      alert('取款成功')
      // 更新余额显示
      checkBalance()
      // 重置金额
      withdrawAmount.value = 0
    } else {
      alert(response.data.message)
    }
  } catch (error) {
    console.error('取款失败:', error)
    alert('取款失败')
  }
}

onMounted(() => {
  fetchAtmMachines()
})
</script>

<style scoped>
.atm-operation {
  max-width: 800px;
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
  display: flex;
  align-items: center;
  gap: 1rem;
  flex-wrap: wrap;
}

.form-group label {
  min-width: 100px;
  font-weight: bold;
}

.form-group input, .form-group select {
  padding: 0.375rem;
  border: 1px solid #ced4da;
  border-radius: 0.25rem;
  flex: 1;
  min-width: 200px;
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

.btn-success {
  background-color: #28a745;
  color: white;
}

.btn-warning {
  background-color: #ffc107;
  color: #212529;
}

.account-info {
  margin-top: 1rem;
  padding: 1rem;
  background-color: #e9ecef;
  border-radius: 0.25rem;
}

.account-info p {
  margin: 0.5rem 0;
}

.operations {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 2rem;
  margin-top: 1rem;
}

.operation {
  padding: 1rem;
  border: 1px solid #dee2e6;
  border-radius: 0.25rem;
}

.operation h3 {
  margin-top: 0;
  color: #495057;
}
</style>