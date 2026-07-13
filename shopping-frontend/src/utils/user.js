// utils/user.js
import { useAuthStore } from '@/stores/auth'

export function getCurrentUser() {
    const authStore = useAuthStore()
    return authStore.user
}

export function getCurrentUserId() {
    const authStore = useAuthStore()
    return authStore.user?.id
}

export function isLoggedIn() {
    const authStore = useAuthStore()
    return !!authStore.user
}