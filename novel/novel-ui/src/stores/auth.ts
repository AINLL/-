import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { api } from '@/api'
import type { UserProfileDto } from '@/api/types'

const TOKEN_KEY = 'novel_token'

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(localStorage.getItem(TOKEN_KEY))
  const profile = ref<UserProfileDto | null>(null)

  const isLoggedIn = computed(() => !!token.value)

  function setToken(t: string | null) {
    token.value = t
    if (t) localStorage.setItem(TOKEN_KEY, t)
    else localStorage.removeItem(TOKEN_KEY)
  }

  async function login(username: string, password: string) {
    const { token: t } = await api.login(username, password)
    setToken(t)
    await refreshProfile()
  }

  async function register(username: string, password: string, email?: string, nickname?: string) {
    const { token: t } = await api.register({ username, password, email, nickname })
    setToken(t)
    await refreshProfile()
  }

  async function refreshProfile() {
    if (!token.value) {
      profile.value = null
      return
    }
    profile.value = await api.me()
  }

  function logout() {
    setToken(null)
    profile.value = null
  }

  return { token, profile, isLoggedIn, login, register, refreshProfile, logout }
})
