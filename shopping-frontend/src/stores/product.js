import { defineStore } from 'pinia'
import { ref } from 'vue'
import { productApi } from '@/api/product'

export const useProductStore = defineStore('product', () => {
    const products = ref([])
    const currentProduct = ref(null)
    const loading = ref(false)
    const error = ref(null)
    const pagination = ref({
        page: 1,
        pageSize: 10,
        total: 0
    })

    // Actions
    const fetchAllProducts = async () => {
        loading.value = true
        error.value = null
        try {
            const response = await productApi.getAll()
            if (response.data) {
                products.value = response.data
            }
            return response
        } catch (err) {
            error.value = err.message
            throw err
        } finally {
            loading.value = false
        }
    }

    const fetchProductById = async (id) => {
        loading.value = true
        error.value = null
        try {
            const response = await productApi.getById(id)
            if (response.data) {
                currentProduct.value = response.data
            }
            return response
        } catch (err) {
            error.value = err.message
            throw err
        } finally {
            loading.value = false
        }
    }

    const fetchProductsByPage = async (page = 1, pageSize = 10) => {
        loading.value = true
        error.value = null
        try {
            const response = await productApi.getByPage(page, pageSize)
            if (response.data) {
                products.value = response.data.products || []
                pagination.value = {
                    page,
                    pageSize,
                    total: response.data.total || 0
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

    const searchProductsByName = async (name) => {
        loading.value = true
        error.value = null
        try {
            const response = await productApi.searchByName(name)
            if (response.data) {
                products.value = response.data
            }
            return response
        } catch (err) {
            error.value = err.message
            throw err
        } finally {
            loading.value = false
        }
    }

    const createProduct = async (productData) => {
        loading.value = true
        error.value = null
        try {
            const response = await productApi.create(productData)
            return response
        } catch (err) {
            error.value = err.message
            throw err
        } finally {
            loading.value = false
        }
    }

    const updateProduct = async (id, productData) => {
        loading.value = true
        error.value = null
        try {
            const response = await productApi.update(id, productData)
            if (response.data?.success) {
                // 更新本地数据
                const index = products.value.findIndex(p => p.id === id)
                if (index !== -1) {
                    products.value[index] = { ...products.value[index], ...productData }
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

    const deleteProduct = async (id) => {
        loading.value = true
        error.value = null
        try {
            const response = await productApi.deleteById(id)
            if (response.data?.success) {
                // 从本地移除
                products.value = products.value.filter(p => p.id !== id)
            }
            return response
        } catch (err) {
            error.value = err.message
            throw err
        } finally {
            loading.value = false
        }
    }

    const fetchAvailableProducts = async () => {
        loading.value = true
        error.value = null
        try {
            const response = await productApi.getAvailableProducts()
            if (response.data) {
                products.value = response.data
            }
            return response
        } catch (err) {
            error.value = err.message
            throw err
        } finally {
            loading.value = false
        }
    }

    const decreaseStock = async (id, quantity) => {
        loading.value = true
        error.value = null
        try {
            const response = await productApi.decreaseStock(id, quantity)
            return response
        } catch (err) {
            error.value = err.message
            throw err
        } finally {
            loading.value = false
        }
    }

    const increaseStock = async (id, quantity) => {
        loading.value = true
        error.value = null
        try {
            const response = await productApi.increaseStock(id, quantity)
            return response
        } catch (err) {
            error.value = err.message
            throw err
        } finally {
            loading.value = false
        }
    }

    const clearCurrentProduct = () => {
        currentProduct.value = null
    }

    return {
        products,
        currentProduct,
        loading,
        error,
        pagination,
        fetchAllProducts,
        fetchProductById,
        fetchProductsByPage,
        searchProductsByName,
        createProduct,
        updateProduct,
        deleteProduct,
        fetchAvailableProducts,
        decreaseStock,
        increaseStock,
        clearCurrentProduct
    }
})