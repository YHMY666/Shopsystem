import request from '@/utils/request'

export const orderApi = {
    // 根据ID查询订单
    getById(id) {
        return request({
            url: `/orders/${id}`,
            method: 'get'
        })
    },

    // 根据订单号查询订单
    getByOrderNo(orderNo) {
        return request({
            url: `/orders/orderNo/${orderNo}`,
            method: 'get'
        })
    },

    // 根据用户ID查询订单列表
    getByUserId(userId) {
        return request({
            url: `/orders/user/${userId}`,
            method: 'get'
        })
    },

    // 根据状态查询订单列表
    getByStatus(status) {
        return request({
            url: `/orders/status/${status}`,
            method: 'get'
        })
    },

    // 查询所有订单
    getAll() {
        return request({
            url: '/orders',
            method: 'get'
        })
    },

    // 创建订单
    create(data) {
        return request({
            url: '/orders',
            method: 'post',
            data
        })
    },

    // 更新订单信息
    update(id, data) {
        return request({
            url: `/orders/${id}`,
            method: 'put',
            data
        })
    },

    // 更新订单状态
    updateStatus(id, status) {
        return request({
            url: `/orders/${id}/status`,
            method: 'patch',
            params: { status }
        })
    },

    // 更新订单金额
    updateTotalAmount(id, totalAmount) {
        return request({
            url: `/orders/${id}/amount`,
            method: 'patch',
            params: { totalAmount }
        })
    },

    // 删除订单
    deleteById(id) {
        return request({
            url: `/orders/${id}`,
            method: 'delete'
        })
    },

    // 根据用户ID删除订单
    deleteByUserId(userId) {
        return request({
            url: `/orders/user/${userId}`,
            method: 'delete'
        })
    },

    // 批量更新订单状态
    batchUpdateStatus(ids, status) {
        return request({
            url: '/orders/batch/status',
            method: 'patch',
            params: { ids, status }
        })
    },

    // 分页查询订单
    getByPage(page, pageSize) {
        return request({
            url: '/orders/page',
            method: 'get',
            params: { page, pageSize }
        })
    },

    // 根据用户ID和状态查询订单
    getByUserIdAndStatus(userId, status) {
        return request({
            url: `/orders/user/${userId}/status/${status}`,
            method: 'get'
        })
    },

    // 查询包含订单项的完整订单信息
    getByIdWithItems(id) {
        return request({
            url: `/orders/${id}/with-items`,
            method: 'get'
        })
    },

    // 根据用户ID查询包含订单项的完整订单列表
    getByUserIdWithItems(userId) {
        return request({
            url: `/orders/user/${userId}/with-items`,
            method: 'get'
        })
    },

    // 统计订单总数
    countAll() {
        return request({
            url: '/orders/count',
            method: 'get'
        })
    },

    // 根据状态统计订单数量
    countByStatus(status) {
        return request({
            url: `/orders/count/status/${status}`,
            method: 'get'
        })
    },

    // 统计用户订单数量
    countByUserId(userId) {
        return request({
            url: `/orders/count/user/${userId}`,
            method: 'get'
        })
    },

    // 获取订单金额统计
    getTotalAmountByStatus(status) {
        return request({
            url: `/orders/amount/status/${status}`,
            method: 'get'
        })
    },

    // 获取用户总消费金额
    getUserTotalConsumption(userId) {
        return request({
            url: `/orders/user/${userId}/total-consumption`,
            method: 'get'
        })
    },

    // 检查订单是否存在
    exists(id) {
        return request({
            url: `/orders/${id}/exists`,
            method: 'get'
        })
    },

    // 检查订单号是否存在
    existsByOrderNo(orderNo) {
        return request({
            url: `/orders/orderNo/${orderNo}/exists`,
            method: 'get'
        })
    },

    // 分页查询结果（包含总数）
    getByPageWithCount(page, pageSize) {
        return request({
            url: '/orders/page-with-count',
            method: 'get',
            params: { page, pageSize }
        })
    }
}