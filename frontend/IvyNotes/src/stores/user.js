import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api/auth'
import { userApi } from '@/api/user'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(null)
  const isLoggedIn = computed(() => !!token.value)
  const role = computed(() => userInfo.value?.roles?.[0] || '')
  const isTeacher = computed(() => role.value === 'TEACHER' || role.value === 'ADMIN')
  const isStudent = computed(() => role.value === 'STUDENT')

  async function login(params) {
    const data = await authApi.login(params)
    token.value = data.token
    userInfo.value = data.user
    localStorage.setItem('token', data.token)
    return data
  }

  async function fetchUserInfo() {
    const data = await userApi.getMe()
    userInfo.value = {
      ...data,
      roles: data.roles || (data.roleCode ? [data.roleCode] : []),
      permissions: data.permissions || []
    }
  }

  function logout() {
    authApi.logout().catch(() => {})
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
  }

  return { token, userInfo, isLoggedIn, role, isTeacher, isStudent, login, fetchUserInfo, logout }
})
