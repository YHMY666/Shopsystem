import request from '@/utils/request'

export const orderItemApi = {
    // 根据ID查询订单项
    getById(id) {
        return request({
            url: `/order-items/${id}`,
            method: 'get'
        })
    },

    // 根据订单ID查询所有订单项
    getByOrderId(orderId) {
        return request({
            url: `/order-items/order/${orderId}`,
            method: 'get'
        })
    },

    // 根据商品ID查询订单项
    getByProductId(productId) {
        return request({
            url: `/order-items/product/${productId}`,
            method: 'get'
        })
    },

    // 创建订单项
    create(data) {
        return request({
            url: '/order-items',
            method: 'post',
            data
        })
    },

    // 批量创建订单项
    batchCreate(data) {
        return request({
            url: '/order-items/batch',
            method: 'post',
            data
        })
    },

    // 更新订单项数量
    updateQuantity(id, quantity) {
        return request({
            url: `/order-items/${id}/quantity`,
            method: 'patch',
            params: { quantity }
        })
    },

    // 删除订单项
    deleteById(id) {
        return request({
            url: `/order-items/${id}`,
            method: 'delete'
        })
    },

    // 根据订单ID删除所有订单项
    deleteByOrderId(orderId) {
        return request({
            url: `/order-items/order/${orderId}`,
            method: 'delete'
        })
    },

    // 批量删除订单项（根据订单ID列表）
    batchDeleteByOrderIds(orderIds) {
        return request({
            url: '/order-items/batch/orders',
            method: 'delete',
            data: orderIds
        })
    },

    // 统计订单中商品数量
    countByOrderId(orderId) {
        return request({
            url: `/order-items/order/${orderId}/count`,
            method: 'get'
        })
    },

    // 根据订单ID列表查询所有订单项
    getByOrderIds(orderIds) {
        return request({
            url: '/order-items/batch/orders',
            method: 'post',
            data: orderIds
        })
    },

    // 查询包含商品信息的订单项
    getByIdWithProduct(id) {
        return request({
            url: `/order-items/${id}/with-product`,
            method: 'get'
        })
    },

    // 根据订单ID查询包含商品信息的订单项列表
    getByOrderIdWithProducts(orderId) {
        return request({
            url: `/order-items/order/${orderId}/with-products`,
            method: 'get'
        })
    },

    // 计算订单总金额
    calculateOrderTotalAmount(orderId) {
        return request({
            url: `/order-items/order/${orderId}/total-amount`,
            method: 'get'
        })
    },

    // 验证订单项是否存在
    exists(id) {
        return request({
            url: `/order-items/${id}/exists`,
            method: 'get'
        })
    },

    // 根据订单ID和商品ID查询订单项
    getByOrderIdAndProductId(orderId, productId) {
        return request({
            url: `/order-items/order/${orderId}/product/${productId}`,
            method: 'get'
        })
    },

    // 重新计算订单项金额
    recalculateOrderItemAmount(orderItemId, newPrice) {
        return request({
            url: `/order-items/${orderItemId}/recalculate`,
            method: 'post',
            params: { newPrice }
        })
    }
}