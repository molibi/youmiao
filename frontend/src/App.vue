<template>
  <router-view />
</template>

<script setup>
import { onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'

const userStore = useUserStore()
const cartStore = useCartStore()

onMounted(async () => {
  if (userStore.token && !userStore.info) {
    await userStore.fetchInfo()
  }
  await cartStore.load()
})
</script>
