import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getUserInfo } from '../api/user'
import * as authApi from '../api/auth'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(null)
  const permissions = ref([])
  const roles = ref([])

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() =>
    roles.value.some(r => r === 'super-admin') ||
    permissions.value.includes('problem:add')
  )
  const username = computed(() => userInfo.value?.username || '')

  function hasPermission(perm) {
    if (roles.value.includes('super-admin')) return true
    return permissions.value.includes(perm)
  }

  async function loginAction(identification, password) {
    const res = await authApi.login(identification, password)
    token.value = res.data
    localStorage.setItem('token', res.data)
    await fetchUserInfo()
    return res
  }

  async function loginByEmailCodeAction(email, emailCode) {
    const res = await authApi.loginByEmailCode(email, emailCode)
    token.value = res.data
    localStorage.setItem('token', res.data)
    await fetchUserInfo()
    return res
  }

  async function registerAction(data) {
    return await authApi.register(data)
  }

  async function fetchUserInfo() {
    if (!token.value) return
    try {
      const res = await getUserInfo()
      userInfo.value = res.data
      permissions.value = res.data.permissions || []
      roles.value = res.data.roles || []
    } catch {
      logout()
    }
  }

  async function refreshUserInfo() {
    await fetchUserInfo()
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    permissions.value = []
    roles.value = []
    localStorage.removeItem('token')
  }

  return {
    token,
    userInfo,
    permissions,
    roles,
    isLoggedIn,
    isAdmin,
    username,
    hasPermission,
    loginAction,
    loginByEmailCodeAction,
    registerAction,
    fetchUserInfo,
    refreshUserInfo,
    logout
  }
})
