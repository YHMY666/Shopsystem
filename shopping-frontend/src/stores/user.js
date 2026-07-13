import { defineStore } from 'pinia'
import { ref,computed} from 'vue'
import { userApi } from '@/api/user'



export const useAuthStore  = defineStore('user', () => {
    const users = ref([])
    const currentUser = ref(null)
    const loading = ref(false)
    const error = ref(null)

    // Actions
    const fetchAllUsers = async () => {
        loading.value = true
        error.value = null
        try {
            const response = await userApi.getAllUsers()
            if (response.data?.success) {
                users.value = response.data.data
            }
            return response
        } catch (err) {
            error.value = err.message
            throw err
        } finally {
            loading.value = false
        }
    }

    const fetchUserById = async (id) => {
        loading.value = true
        error.value = null
        try {
            const response = await userApi.getUserById(id)
            if (response.data?.success) {
                currentUser.value = response.data.data
            }
            return response
        } catch (err) {
            error.value = err.message
            throw err
        } finally {
            loading.value = false
        }
    }

    const createUser = async (userData) => {
        loading.value = true
        error.value = null
        try {
            const response = await userApi.createUser(userData)
            return response
        } catch (err) {
            error.value = err.message
            throw err
        } finally {
            loading.value = false
        }
    }

    const updateUser = async (id, userData) => {
        loading.value = true
        error.value = null
        try {
            const response = await userApi.updateUser(id, userData)
            if (response.data?.success) {
                // 更新本地数据
                const index = users.value.findIndex(u => u.id === id)
                if (index !== -1) {
                    users.value[index] = { ...users.value[index], ...userData }
                }
            }
            return response
        } catch (err) {
            error.value = err.message
            throw err
        } finally {
            loading.value = false
        }
    }

    const deleteUser = async (id) => {
        loading.value = true
        error.value = null
        try {
            const response = await userApi.deleteUser(id)
            if (response.data?.success) {
                // 从本地移除
                users.value = users.value.filter(u => u.id !== id)
            }
            return response
        } catch (err) {
            error.value = err.message
            throw err
        } finally {
            loading.value = false
        }
    }

    const fetchUsersByRole = async (role) => {
        loading.value = true
        error.value = null
        try {
            const response = await userApi.getUsersByRole(role)
            if (response.data?.success) {
                users.value = response.data.data
            }
            return response
        } catch (err) {
            error.value = err.message
            throw err
        } finally {
            loading.value = false
        }
    }

    const fetchUsersByStatus = async (status) => {
        loading.value = true
        error.value = null
        try {
            const response = await userApi.getUsersByStatus(status)
            if (response.data?.success) {
                users.value = response.data.data
            }
            return response
        } catch (err) {
            error.value = err.message
            throw err
        } finally {
            loading.value = false
        }
    }

    const clearCurrentUser = () => {
        currentUser.value = null
    }
// 在 return 语句前添加计算属性，但要注意使用正确的变量名
    const getUserInfo = computed(() => currentUser.value)

    const getUserId = computed(() => currentUser.value?.id)

    const getUsername = computed(() => currentUser.value?.username)

    const getUserRole = computed(() => currentUser.value?.role)

    const isUserLoggedIn = computed(() => !!currentUser.value)

    return {
        users,
        currentUser,
        loading,
        error,
        getUserInfo,
        getUserId,
        getUsername,
        getUserRole,
        isUserLoggedIn,
        fetchAllUsers,
        fetchUserById,
        createUser,
        updateUser,
        deleteUser,
        fetchUsersByRole,
        fetchUsersByStatus,
        clearCurrentUser
    }
})