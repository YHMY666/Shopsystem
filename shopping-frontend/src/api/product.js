import request from '@/utils/request'

export const productApi = {
    // 根据ID查询商品
    getById(id) {
        return request({
            url: `/products/${id}`,
            method: 'get'
        })
    },

    // 查询所有商品
    getAll() {
        return request({
            url: '/products',
            method: 'get'
        })
    },

    // 根据状态查询商品
    getByStatus(status) {
        return request({
            url: `/products/status/${status}`,
            method: 'get'
        })
    },

    // 根据商品名称模糊查询
    searchByName(name) {
        return request({
            url: '/products/search',
            method: 'get',
            params: { name }
        })
    },

    // 创建商品
    create(data) {
        return request({
            url: '/products',
            method: 'post',
            data
        })
    },

    // 更新商品信息
    update(id, data) {
        return request({
            url: `/products/${id}`,
            method: 'put',
            data
        })
    },

    // 删除商品
    deleteById(id) {
        return request({
            url: `/products/${id}`,
            method: 'delete'
        })
    },

    // 分页查询商品
    getByPage(page, pageSize) {
        return request({
            url: '/products/page',
            method: 'get',
            params: { page, pageSize }
        })
    },

    // 检查商品是否可用
    isProductAvailable(id) {
        return request({
            url: `/products/${id}/available`,
            method: 'get'
        })
    },

    // 减少商品库存
    decreaseStock(id, quantity) {
        return request({
            url: `/products/${id}/decrease-stock`,
            method: 'post',
            params: { quantity }
        })
    },

    // 增加商品库存
    increaseStock(id, quantity) {
        return request({
            url: `/products/${id}/increase-stock`,
            method: 'post',
            params: { quantity }
        })
    },

    // 获取所有上架商品
    getAvailableProducts() {
        return request({
            url: '/products/available',
            method: 'get'
        })
    },

    getProductsWithDebug() {
        return request({
            url: '/products',
            method: 'get'
        })
    }
}