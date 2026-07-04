import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import UserManagementView from '../views/UserManagementView.vue'
import AtmMachineView from '../views/AtmMachineView.vue'
import TransactionView from '../views/TransactionView.vue'
import AtmOperationView from '../views/AtmOperationView.vue'
import LoginView from '../views/LoginView.vue'
import ProfileView from '../views/ProfileView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
      component: HomeView
    },
    {
      path: '/login',
      name: 'login',
      component: LoginView
    },
    {
      path: '/profile',
      name: 'profile',
      component: ProfileView
    },
    {
      path: '/users',
      name: 'users',
      component: UserManagementView
    },
    {
      path: '/atm-machines',
      name: 'atm-machines',
      component: AtmMachineView
    },
    {
      path: '/atm-operation',
      name: 'atm-operation',
      component: AtmOperationView
    },
    {
      path: '/transactions',
      name: 'transactions',
      component: TransactionView
    }
  ]
})

export default router