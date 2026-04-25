import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import axios from 'axios'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const username = ref(localStorage.getItem('username') || '')
  const role = ref(localStorage.getItem('role') || '')
  const realName = ref(localStorage.getItem('realName') || '')
  const menus = ref(JSON.parse(localStorage.getItem('menus') || '[]'))
  const permissions = ref(JSON.parse(localStorage.getItem('permissions') || '[]'))
  
  const isAdmin = computed(() => role.value === 'ADMIN')
  const isManager = computed(() => role.value === 'MANAGER' || role.value === 'ADMIN')
  const isClerk = computed(() => role.value === 'CLERK')
  
  function hasPermission(permission) {
    if (isAdmin.value) {
      return true
    }
    return permissions.value.includes(permission)
  }
  
  function hasMenu(path) {
    if (isAdmin.value) {
      return true
    }
    return menus.value.some(menu => menu.path === path)
  }
  
  function setUser(data) {
    token.value = data.token
    username.value = data.username
    role.value = data.role
    realName.value = data.realName
    if (data.menus) {
      menus.value = data.menus
    }
    if (data.permissions) {
      permissions.value = data.permissions
    }
    
    localStorage.setItem('token', data.token)
    localStorage.setItem('username', data.username)
    localStorage.setItem('role', data.role)
    localStorage.setItem('realName', data.realName)
    localStorage.setItem('menus', JSON.stringify(menus.value))
    localStorage.setItem('permissions', JSON.stringify(permissions.value))
  }
  
  function setMenusAndPermissions(menusData, permissionsData) {
    menus.value = menusData
    permissions.value = permissionsData
    
    localStorage.setItem('menus', JSON.stringify(menusData))
    localStorage.setItem('permissions', JSON.stringify(permissionsData))
  }
  
  function clearUser() {
    token.value = ''
    username.value = ''
    role.value = ''
    realName.value = ''
    menus.value = []
    permissions.value = []
    
    localStorage.removeItem('token')
    localStorage.removeItem('username')
    localStorage.removeItem('role')
    localStorage.removeItem('realName')
    localStorage.removeItem('menus')
    localStorage.removeItem('permissions')
  }
  
  async function login(loginForm) {
    const response = await axios.post('/api/auth/login', loginForm)
    setUser(response.data)
    
    try {
      const menuResponse = await axios.get('/api/menus/visible')
      const allMenus = menuResponse.data
      const userPermissions = extractPermissions(allMenus)
      setMenusAndPermissions(allMenus, userPermissions)
    } catch (e) {
      console.error('获取菜单权限失败', e)
    }
    
    return response.data
  }
  
  function extractPermissions(menusList) {
    const perms = []
    function traverse(menuList) {
      for (const menu of menuList) {
        if (menu.permission) {
          perms.push(menu.permission)
        }
        if (menu.children && menu.children.length > 0) {
          traverse(menu.children)
        }
      }
    }
    traverse(menusList)
    return perms
  }
  
  async function logout() {
    clearUser()
  }
  
  return {
    token,
    username,
    role,
    realName,
    menus,
    permissions,
    isAdmin,
    isManager,
    isClerk,
    hasPermission,
    hasMenu,
    setUser,
    setMenusAndPermissions,
    clearUser,
    login,
    logout
  }
})
