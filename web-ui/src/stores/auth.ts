import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { getProfileApi, loginApi, type UserProfile } from '@/api/auth'

const TOKEN_KEY = 'aea_token'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem(TOKEN_KEY) || '')
  const user = ref<UserProfile | null>(null)
  const isAuthenticated = computed(() => Boolean(token.value))

  async function login(username: string, password: string) {
    const result = await loginApi({ username, password })
    token.value = result.data.accessToken
    localStorage.setItem(TOKEN_KEY, token.value)
    await loadProfile()
  }

  async function loadProfile() {
    if (!token.value) {
      user.value = null
      return
    }
    const result = await getProfileApi()
    user.value = result.data
  }

  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem(TOKEN_KEY)
  }

  return {
    token,
    user,
    isAuthenticated,
    login,
    loadProfile,
    logout
  }
})
