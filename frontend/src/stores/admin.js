import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import * as adminApi from '@/api/admin'
import { ADMIN_TOKEN_KEY } from '@/api/request'

const INFO_KEY = 'youmiao_admin_info'

export const useAdminStore = defineStore('admin', () => {
  const token = ref(localStorage.getItem(ADMIN_TOKEN_KEY) || '')
  const profile = ref(JSON.parse(localStorage.getItem(INFO_KEY) || 'null'))

  const isLogin = computed(() => !!token.value)
  const displayName = computed(() => profile.value?.name || profile.value?.userName || '管理员')

  async function login(payload) {
    const data = await adminApi.adminLogin(payload)
    token.value = data.token
    profile.value = { id: data.id, name: data.name, userName: data.userName }
    localStorage.setItem(ADMIN_TOKEN_KEY, data.token)
    localStorage.setItem(INFO_KEY, JSON.stringify(profile.value))
    return data
  }

  function logout() {
    token.value = ''
    profile.value = null
    localStorage.removeItem(ADMIN_TOKEN_KEY)
    localStorage.removeItem(INFO_KEY)
  }

  return { token, profile, isLogin, displayName, login, logout }
})
