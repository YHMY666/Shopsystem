<template>
  <router-view />
</template>

<script setup>
import { onMounted } from 'vue'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()

onMounted(() => {
  // 初始化时检查token
  const token = localStorage.getItem('token')
  if (token) {
    authStore.setToken(token)
  }
})
</script>