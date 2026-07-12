import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, getUserInfo, logout as logoutApi } from '@/api/modules/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref<any>(null)
  const roles = ref<string[]>([])
  const permissions = ref<string[]>([])

  const isLoggedIn = computed(() => !!token.value)
  const avatar = computed(() => userInfo.value?.avatar || '')
  const username = computed(() => userInfo.value?.username || '')

  async function login(data: { username: string; password: string; captcha: string }) {
    const res: any = await loginApi(data)
    token.value = res.token
    localStorage.setItem('token', res.token)
    await fetchUserInfo()
  }

  async function fetchUserInfo() {
    const res: any = await getUserInfo()
    userInfo.value = res.data
    roles.value = res.data?.roles || []
    permissions.value = res.data?.permissions || []
  }

  async function logout() {
    try { await logoutApi() } catch (e) { /* ignore */ }
    token.value = ''
    userInfo.value = null
    roles.value = []
    permissions.value = []
    localStorage.removeItem('token')
  }

  return { token, userInfo, roles, permissions, isLoggedIn, avatar, username, login, fetchUserInfo, logout }
})
