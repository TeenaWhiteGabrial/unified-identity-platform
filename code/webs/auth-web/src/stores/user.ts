import { defineStore } from 'pinia'
import { ref } from 'vue'
import { authApi, encryptPassword } from '@/api'

export const useUserStore = defineStore('auth-user', () => {
  const userInfo = ref<any>(null)

  async function login(username: string, password: string, captchaCode: string, captchaKey: string) {
    const encryptedPassword = await encryptPassword(password)
    const tokenRes = await authApi.login({
      username,
      password: encryptedPassword,
      captchaCode,
      captchaKey,
    }) as any
    localStorage.setItem('auth_token', tokenRes.data.token)
    await refresh()
  }

  async function refresh() {
    const res = await authApi.getUserInfo() as any
    userInfo.value = res.data
    return userInfo.value
  }

  function logout() {
    localStorage.removeItem('auth_token')
    localStorage.removeItem('auth_exchange')
    userInfo.value = null
  }

  return { userInfo, login, refresh, logout }
})
