import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import * as userApi from '@/api/user'
import { USER_TOKEN_KEY } from '@/api/request'
import { useCartStore } from './cart'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem(USER_TOKEN_KEY) || '')
  const info = ref(null)
  const isLogin = computed(() => !!token.value)

  async function login(payload) {
    const data = await userApi.login(payload)
    token.value = data.token
    localStorage.setItem(USER_TOKEN_KEY, data.token)
    await fetchInfo()
    const cart = useCartStore()
    await cart.load()
    return data
  }

  async function fetchInfo() {
    if (!token.value) return null
    try {
      info.value = await userApi.getUserInfo()
    } catch (e) {
      info.value = null
    }
    return info.value
  }

  function setInfo(data) {
    info.value = { ...(info.value || {}), ...data }
  }

  function logout() {
    token.value = ''
    info.value = null
    localStorage.removeItem(USER_TOKEN_KEY)
    const cart = useCartStore()
    cart.reset()
  }

  return { token, info, isLogin, login, fetchInfo, setInfo, logout }
})
