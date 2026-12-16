import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import * as userApi from '@/api/user'
import { USER_TOKEN_KEY } from '@/api/request'

export const useCartStore = defineStore('cart', () => {
  const items = ref([])
  const loading = ref(false)

  const count = computed(() => items.value.reduce((sum, item) => sum + (item.number || 0), 0))
  const amount = computed(() => items.value.reduce((sum, item) => sum + Number(item.amount || 0) * (item.number || 0), 0))
  const hasService = computed(() => items.value.some((item) => item.setmealId != null))

  async function load() {
    if (!localStorage.getItem(USER_TOKEN_KEY)) {
      items.value = []
      return []
    }
    loading.value = true
    try {
      items.value = (await userApi.getCart()) || []
    } catch (e) {
      items.value = []
    } finally {
      loading.value = false
    }
    return items.value
  }

  async function add(payload, quantity = 1) {
    for (let i = 0; i < quantity; i++) {
      await userApi.addCart(payload)
    }
    await load()
  }

  async function sub(payload) {
    await userApi.subCart(payload)
    await load()
  }

  async function remove(id) {
    await userApi.deleteCartItem(id)
    await load()
  }

  async function clean() {
    await userApi.cleanCart()
    items.value = []
  }

  function reset() {
    items.value = []
  }

  return { items, loading, count, amount, hasService, load, add, sub, remove, clean, reset }
})
