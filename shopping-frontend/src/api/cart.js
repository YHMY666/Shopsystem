import request from '@/utils/request'

export const cartApi = {
    // 根据ID获取购物车项
    getCartItemById(id) {
        return request({
            url: `/cart/item/${id}`,
            method: 'get'
        })
    },

    // 根据用户ID获取购物车列表
    getCartByUserId(userId) {
        return request({
            url: `/cart/user/${userId}`,
            method: 'get'
        })
    },

    // 添加商品到购物车
    addToCart(userId, productId, quantity) {
        return request({
            url: '/cart/add',
            method: 'post',
            params: { userId, productId, quantity }
        })
    },

    // 更新购物车商品数量
    updateQuantity(id, quantity) {
        return request({
            url: `/cart/quantity/${id}`,
            method: 'put',
            params: { quantity }
        })
    },

    // 增加购物车商品数量
    increaseQuantity(id, quantity) {
        return request({
            url: `/cart/increase/${id}`,
            method: 'put',
            params: { quantity }
        })
    },

    // 减少购物车商品数量
    decreaseQuantity(id, quantity) {
        return request({
            url: `/cart/decrease/${id}`,
            method: 'put',
            params: { quantity }
        })
    },

    // 删除购物车项
    removeCartItem(id) {
        return request({
            url: `/cart/item/${id}`,
            method: 'delete'
        })
    },

    // 清空用户购物车
    clearCart(userId) {
        return request({
            url: `/cart/clear/${userId}`,
            method: 'delete'
        })
    },

    // 根据商品ID删除购物车项
    removeCartItemByProduct(userId, productId) {
        return request({
            url: '/cart/product',
            method: 'delete',
            params: { userId, productId }
        })
    },

    // 批量删除购物车项
    batchRemoveCartItems(ids) {
        return request({
            url: '/cart/batch',
            method: 'delete',
            data: ids
        })
    },

    // 清空选中商品
    clearSelectedItems(userId, productIds) {
        return request({
            url: `/cart/clear-selected/${userId}`,
            method: 'delete',
            data: productIds
        })
    },

    // 获取购物车项详情（包含商品信息）
    getCartItemWithProduct(id) {
        return request({
            url: `/cart/item-with-product/${id}`,
            method: 'get'
        })
    },

    // 获取购物车详情（包含商品信息）
    getCartWithProducts(userId) {
        return request({
            url: `/cart/with-products/${userId}`,
            method: 'get'
        })
    },

    // 统计购物车商品总件数
    sumCartItemsQuantity(userId) {
        return request({
            url: `/cart/sum-quantity/${userId}`,
            method: 'get'
        })
    },

    // 检查商品是否在购物车中
    isProductInCart(userId, productId) {
        return request({
            url: '/cart/check',
            method: 'get',
            params: { userId, productId }
        })
    },

    // 计算购物车总金额
    getCartTotalAmount(userId) {
        return request({
            url: `/cart/total-amount/${userId}`,
            method: 'get'
        })
    },

    // 更新购物车项创建时间
    updateCartItemCreatedTime(id, createdTime) {
        return request({
            url: `/cart/created-time/${id}`,
            method: 'put',
            params: { createdTime }
        })
    },

    // 批量更新购物车项
    batchUpdateCartItems(cartItems) {
        return request({
            url: '/cart/batch-update',
            method: 'put',
            data: cartItems
        })
    },

    // 获取有效购物车项
    getValidCartItems(userId) {
        return request({
            url: `/cart/valid-items/${userId}`,
            method: 'get'
        })
    }
}