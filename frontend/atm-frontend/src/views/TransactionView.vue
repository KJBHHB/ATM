<template>
  <div class="transaction">
    <h1>交易记录</h1>
    
    <div class="filters">
      <div class="form-group">
        <label for="cardNumber">按卡号查询:</label>
        <input type="text" id="cardNumber" v-model="filterCardNumber" placeholder="输入卡号">
        <button @click="fetchTransactions" class="btn btn-primary">查询</button>
        <button @click="resetFilter" class="btn btn-secondary">显示全部</button>
      </div>
    </div>
    
    <div class="table-container">
      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>交易类型</th>
            <th>金额</th>
            <th>交易前余额</th>
            <th>交易后余额</th>
            <th>转出卡号</th>
            <th>转入卡号</th>
            <th>ATM机编号</th>
            <th>描述</th>
            <th>交易时间</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="transaction in transactions" :key="transaction.id">
            <td>{{ transaction.id }}</td>
            <td>{{ getTransactionTypeText(transaction.transactionType) }}</td>
            <td>¥{{ transaction.amount }}</td>
            <td>¥{{ transaction.balanceBefore }}</td>
            <td>¥{{ transaction.balanceAfter }}</td>
            <td>{{ transaction.fromCard }}</td>
            <td>{{ transaction.toCard }}</td>
            <td>{{ transaction.atmMachineCode }}</td>
            <td>{{ transaction.description }}</td>
            <td>{{ formatDate(transaction.createdAt) }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import axios from 'axios'
import AuthService from '../services/authService'

interface Transaction {
  id?: number
  transactionType: string
  amount: number
  balanceBefore: number
  balanceAfter: number
  fromCard: string
  toCard: string
  atmMachineCode: string
  description: string
  createdAt?: string
}

const transactions = ref<Transaction[]>([])
const filterCardNumber = ref('')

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

// 获取交易记录
const fetchTransactions = async () => {
  try {
    let response
    if (filterCardNumber.value) {
      // 按卡号查询
      response = await apiClient.get(`/transactions/card/${filterCardNumber.value}`)
    } else {
      // 获取所有交易记录
      response = await apiClient.get('/transactions')
    }
    
    if (response.data.success) {
      transactions.value = response.data.data
    }
  } catch (error) {
    console.error('获取交易记录失败:', error)
    if (axios.isAxiosError(error) && error.response?.status === 403) {
      alert('权限不足，仅管理员可访问')
    }
  }
}

// 重置筛选条件
const resetFilter = () => {
  filterCardNumber.value = ''
  fetchTransactions()
}

// 获取交易类型文本
const getTransactionTypeText = (type: string) => {
  switch (type) {
    case 'DEPOSIT': return '存款'
    case 'WITHDRAW': return '取款'
    case 'TRANSFER': return '转账'
    default: return type
  }
}

// 格式化日期
const formatDate = (dateString: string | undefined) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN')
}

onMounted(() => {
  fetchTransactions()
})
</script>

<style scoped>
.filters {
  margin-bottom: 1rem;
  padding: 1rem;
  background-color: #f8f9fa;
  border-radius: 0.5rem;
}

.form-group {
  display: flex;
  align-items: end;
  gap: 1rem;
}

.form-group label {
  margin-bottom: 0.5rem;
}

.form-group input {
  padding: 0.375rem;
  border: 1px solid #ced4da;
  border-radius: 0.25rem;
}

.btn {
  padding: 0.375rem 0.75rem;
  border: none;
  border-radius: 0.25rem;
  cursor: pointer;
}

.btn-primary {
  background-color: #007bff;
  color: white;
}

.btn-secondary {
  background-color: #6c757d;
  color: white;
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
  white-space: nowrap;
}

th {
  background-color: #f8f9fa;
}
</style>