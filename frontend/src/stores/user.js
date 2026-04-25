import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import axios from 'axios'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const username = ref(localStorage.getItem('username') || '')
  const role = ref(localStorage.getItem('role') || '')
  const realName = ref(localStorage.getItem('realName') || '')
  
  const isAdmin = computed(() => role.value === 'ADMIN')
  const isManager = computed(() => role.value === 'MANAGER' || role.value === 'ADMIN')
  const isClerk = computed(() => role.value === 'CLERK')
  
  function setUser(data) {
    token.value = data.token
    username.value = data.username
    role.value = data.role
    realName.value = data.realName
    
    localStorage.setItem('token', data.token)
    localStorage.setItem('username', data.username)
    localStorage.setItem('role', data.role)
    localStorage.setItem('realName', data.realName)
  }
  
  function clearUser() {
    token.value = ''
    username.value = ''
    role.value = ''
    realName.value = ''
    
    localStorage.removeItem('token')
    localStorage.removeItem('username')
    localStorage.removeItem('role')
    localStorage.removeItem('realName')
  }
  
  async function login(loginForm) {
    const response = await axios.post('/api/auth/login', loginForm)
    setUser(response.data)
    return response.data
  }
  
  async function logout() {
    clearUser()
  }
  
  return {
    token,
    username,
    role,
    realName,
    isAdmin,
    isManager,
    isClerk,
    login,
    logout
  }
})
