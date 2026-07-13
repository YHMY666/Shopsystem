import { defineStore } from 'pinia'
import { ref } from 'vue'
import { orderApi } from '@/api/order'

export const useOrderStore = defineStore('order', () => {
    const orders = ref([])
    const currentOrder = ref(null)
    const loading = ref(false)
    error.value = null
    const pagination = ref({
        page: 1,
        pageSize: 10,
        total: 0
    })

    // Actions
    const fetchAllOrders = async () => {
        loading.value = true
        error.value = null
        try {
            const response = await orderApi.getAll()
            if (response.data) {
                orders.value = response.data
            }
            return response
        } catch (err) {
            error.value = err.message
            throw err
        } finally {
            loading.value = false
        }
    }

    const fetchOrderById = async (id) => {
        loading.value = true
        error.value = null
        try {
            const response = await orderApi.getById(id)
            if (response.data) {
                currentOrder.value = response.data
            }
            return response
        } catch (err) {
            error.value = err.message
            throw err
        } finally {
            loading.value = false
        }
    }

    const fetchOrdersByUserId = async (userId) => {
        loading.value = true
        error.value = null
        try {
            const response = await orderApi.getByUserId(userId)
            if (response.data) {
                orders.value = response.data
            }
            return response
        } catch (err) {
            error.value = err.message
            throw err
        } finally {
            loading.value = false
        }
    }

    const fetchOrdersByPage = async (page = 1, pageSize = 10) => {
        loading.value = true
        error.value = null
        try {
            const response = await orderApi.getByPage(page, pageSize)
            if (response.data) {
                orders.value = response.data
            }
            return response
        } catch (err) {
            error.value = err.message
            throw err
        } finally {
            loading.value = false
        }
    }

    const fetchOrdersWithItems = async (userId) => {
        loading.value = true
        error.value = null
        try {
            const response = await orderApi.getByUserIdWithItems(userId)
            if (response.data) {
                orders.value = response.data
            }
            return response
        } catch (err) {
            error.value = err.message
            throw err
        } finally {
            loading.value = false
        }
    }

    const createOrder = async (orderData) => {
        loading.value = true
        error.value = null
        try {
            const response = await orderApi.create(orderData)
            return response
        } catch (err) {
            error.value = err.message
            throw err
        } finally {
            loading.value = false
        }
    }

    const updateOrder = async (id, orderData) => {
        loading.value = true
        error.value = null
        try {
            const response = await orderApi.update(id, orderData)
            if (response.data?.success) {
                // 更新本地数据
                const index = orders.value.findIndex(o => o.id === id)
                if (index !== -1) {
                    orders.value[index] = { ...orders.value[index], ...orderData }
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

    const updateOrderStatus = async (id, status) => {
        loading.value = true
        error.value = null
        try {
            const response = await orderApi.updateStatus(id, status)
            if (response.data?.success) {
                // 更新本地数据
                const order = orders.value.find(o => o.id === id)
                if (order) {
                    order.status = status
                }
                if (currentOrder.value?.id === id) {
                    currentOrder.value.status = status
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

    const deleteOrder = async (id) => {
        loading.value = true
        error.value = null
        try {
            const response = await orderApi.deleteById(id)
            if (response.data?.success) {
                // 从本地移除
                orders.value = orders.value.filter(o => o.id !== id)
            }
            return response
        } catch (err) {
            error.value = err.message
            throw err
        } finally {
            loading.value = false
        }
    }

    const fetchOrdersByStatus = async (status) => {
        loading.value = true
        error.value = null
        try {
            const response = await orderApi.getByStatus(status)
            if (response.data) {
                orders.value = response.data
            }
            return response
        } catch (err) {
            error.value = err.message
            throw err
        } finally {
            loading.value = false
        }
    }

    const fetchOrdersByUserIdAndStatus = async (userId, status) => {
        loading.value = true
        error.value = null
        try {
            const response = await orderApi.getByUserIdAndStatus(userId, status)
            if (response.data) {
                orders.value = response.data
            }
            return response
        } catch (err) {
            error.value = err.message
            throw err
        } finally {
            loading.value = false
        }
    }

    const countAllOrders = async () => {
        loading.value = true
        error.value = null
        try {
            const response = await orderApi.countAll()
            if (response.data) {
                pagination.value.total = response.data
            }
            return response
        } catch (err) {
            error.value = err.message
            throw err
        } finally {
            loading.value = false
        }
    }

    const clearCurrentOrder = () => {
        currentOrder.value = null
    }

    return {
        orders,
        currentOrder,
        loading,
        error,
        pagination,
        fetchAllOrders,
        fetchOrderById,
        fetchOrdersByUserId,
        fetchOrdersByPage,
        fetchOrdersWithItems,
        createOrder,
        updateOrder,
        updateOrderStatus,
        deleteOrder,
        fetchOrdersByStatus,
        fetchOrdersByUserIdAndStatus,
        countAllOrders,
        clearCurrentOrder
    }
})