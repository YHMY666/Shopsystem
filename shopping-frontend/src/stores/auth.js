// src/stores/auth.js - 修改后的代码

import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api/auth'
import { getUserFromToken, isTokenExpired } from '@/utils/auth'

export const useAuthStore = defineStore('auth', () => {
    const token = ref(localStorage.getItem('token') || '')
    const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))

    const isAuthenticated = computed(() => {
        return !!token.value && !isTokenExpired(token.value)
    })

    const userRole = computed(() => user.value?.role || '')

    const setToken = (newToken) => {
        token.value = newToken
        localStorage.setItem('token', newToken)
    }

    const setUser = (userInfo) => {
        if (userInfo) {
            const { password, ...safeUserInfo } = userInfo
            user.value = safeUserInfo
            localStorage.setItem('user', JSON.stringify(safeUserInfo))
        }
    }

    const login = async (credentials) => {
        try {

            const response = await authApi.login(credentials)
            console.log('登录响应:', response)

            // 从响应对象中提取数据
            const responseData = response.data
            console.log('登录响应数据:', responseData)

            // 根据实际API响应结构调整
            if (responseData?.success) {
                const authToken = responseData.token
                const userData = responseData.data || responseData.user

                if (authToken) {
                    setToken(authToken)
                }
                if (userData) {
                    setUser(userData)
                }
                return userData
            }
            // 情况2：响应直接是用户对象（没有包装）
            else if (responseData?.id) {
                const userData = responseData

                // 从响应头获取 token
                const authToken = response.headers?.authorization ||
                    response.headers?.Authorization

                if (authToken) {
                    const token = authToken.replace('Bearer ', '')
                    setToken(token)
                } else {
                    console.warn('登录响应中没有token字段')
                }

                setUser(userData)
                return userData
            }
            // 其他情况
            else {
                throw new Error(responseData?.message || '登录失败')
            }
        } catch (error) {
            console.error('登录错误:', error)
            throw error
        }
    }

    const register = async (userData) => {
        try {
            // 注意：现在返回的是完整响应，需要从 response.data 获取数据
            const response = await authApi.register(userData)
            console.log('注册响应:', response)

            const responseData = response.data

            if (responseData?.success) {
                const authToken = responseData.token
                const newUser = responseData.data || responseData.user

                if (!authToken || !newUser) {
                    throw new Error('注册响应数据不完整')
                }

                setToken(authToken)
                setUser(newUser)
                return newUser
            } else {
                throw new Error(responseData?.message || '注册失败')
            }
        } catch (error) {
            console.error('注册错误:', error)
            throw error
        }
    }

    const logout = () => {
        token.value = ''
        user.value = null
        localStorage.removeItem('token')
        localStorage.removeItem('user')
    }

    return {
        token,
        user,
        isAuthenticated,
        userRole,
        setToken,
        setUser,
        login,
        register,
        logout
    }
})