import { defineStore } from 'pinia'
import { ref } from 'vue'
import { cartApi } from '@/api/cart'
import { useAuthStore } from './auth'

export const useCartStore = defineStore('cart', () => {
    const authStore = useAuthStore()
    const cartItems = ref([])
    const loading = ref(false)
    const error = ref(null)

    // 计算属性
    const totalQuantity = ref(0)
    const totalAmount = ref(0)

    // Actions
    const fetchCartByUserId = async (userId) => {
        loading.value = true
        error.value = null
        try {
            const response = await cartApi.getCartByUserId(userId)
            if (response.data) {
                cartItems.value = response.data
                calculateTotals()
            }
            return response
        } catch (err) {
            error.value = err.message
            throw err
        } finally {
            loading.value = false
        }
    }

    const fetchCartWithProducts = async (userId) => {
        loading.value = true
        error.value = null
        try {
            const response = await cartApi.getCartWithProducts(userId)
            if (response.data) {
                cartItems.value = response.data
                calculateTotals()
            }
            return response
        } catch (err) {
            error.value = err.message
            throw err
        } finally {
            loading.value = false
        }
    }

    const addToCart = async (productId, quantity = 1) => {
        loading.value = true
        error.value = null
        try {
            const userId = authStore.user?.userId
            if (!userId) throw new Error('用户未登录')

            const response = await cartApi.addToCart(userId, productId, quantity)
            if (response.data) {
                await fetchCartWithProducts(userId)
            }
            return response
        } catch (err) {
            error.value = err.message
            throw err
        } finally {
            loading.value = false
        }
    }

    const updateQuantity = async (id, quantity) => {
        loading.value = true
        error.value = null
        try {
            const response = await cartApi.updateQuantity(id, quantity)
            if (response.data) {
                const item = cartItems.value.find(item => item.id === id)
                if (item) {
                    item.quantity = quantity
                    calculateTotals()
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

    const increaseQuantity = async (id, quantity = 1) => {
        loading.value = true
        error.value = null
        try {
            const response = await cartApi.increaseQuantity(id, quantity)
            if (response.data) {
                const item = cartItems.value.find(item => item.id === id)
                if (item) {
                    item.quantity += quantity
                    calculateTotals()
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

    const decreaseQuantity = async (id, quantity = 1) => {
        loading.value = true
        error.value = null
        try {
            const response = await cartApi.decreaseQuantity(id, quantity)
            if (response.data) {
                const item = cartItems.value.find(item => item.id === id)
                if (item) {
                    item.quantity = Math.max(0, item.quantity - quantity)
                    calculateTotals()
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

    const removeCartItem = async (id) => {
        loading.value = true
        error.value = null
        try {
            const response = await cartApi.removeCartItem(id)
            if (response.data) {
                cartItems.value = cartItems.value.filter(item => item.id !== id)
                calculateTotals()
            }
            return response
        } catch (err) {
            error.value = err.message
            throw err
        } finally {
            loading.value = false
        }
    }

    const clearCart = async (userId) => {
        loading.value = true
        error.value = null
        try {
            const response = await cartApi.clearCart(userId)
            if (response.data) {
                cartItems.value = []
                totalQuantity.value = 0
                totalAmount.value = 0
            }
            return response
        } catch (err) {
            error.value = err.message
            throw err
        } finally {
            loading.value = false
        }
    }

    const batchRemoveCartItems = async (ids) => {
        loading.value = true
        error.value = null
        try {
            const response = await cartApi.batchRemoveCartItems(ids)
            if (response.data) {
                cartItems.value = cartItems.value.filter(item => !ids.includes(item.id))
                calculateTotals()
            }
            return response
        } catch (err) {
            error.value = err.message
            throw err
        } finally {
            loading.value = false
        }
    }

    const calculateTotals = () => {
        totalQuantity.value = cartItems.value.reduce((sum, item) => sum + (item.quantity || 0), 0)
        totalAmount.value = cartItems.value.reduce((sum, item) => {
            const price = item.product?.price || item.price || 0
            return sum + (price * (item.quantity || 0))
        }, 0)
    }

    const getCartTotalAmount = async (userId) => {
        loading.value = true
        error.value = null
        try {
            const response = await cartApi.getCartTotalAmount(userId)
            if (response.data) {
                totalAmount.value = response.data
            }
            return response
        } catch (err) {
            error.value = err.message
            throw err
        } finally {
            loading.value = false
        }
    }

    const isProductInCart = async (productId) => {
        loading.value = true
        error.value = null
        try {
            const userId = authStore.user?.userId
            if (!userId) return false

            const response = await cartApi.isProductInCart(userId, productId)
            return response.data || false
        } catch (err) {
            error.value = err.message
            return false
        } finally {
            loading.value = false
        }
    }

    const clearCartData = () => {
        cartItems.value = []
        totalQuantity.value = 0
        totalAmount.value = 0
    }

    return {
        cartItems,
        loading,
        error,
        totalQuantity,
        totalAmount,
        fetchCartByUserId,
        fetchCartWithProducts,
        addToCart,
        updateQuantity,
        increaseQuantity,
        decreaseQuantity,
        removeCartItem,
        clearCart,
        batchRemoveCartItems,
        getCartTotalAmount,
        isProductInCart,
        clearCartData,
        calculateTotals
    }
})