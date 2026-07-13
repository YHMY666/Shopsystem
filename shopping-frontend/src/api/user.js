import request from '@/utils/request'

export const userApi = {
    // 创建用户
    createUser(data) {
        return request({
            url: '/users',
            method: 'post',
            data
        })
    },

    // 获取用户信息
    getUserById(id) {
        return request({
            url: `/users/${id}`,
            method: 'get'
        })
    },

    // 获取所有用户
    getAllUsers() {
        return request({
            url: '/users',
            method: 'get'
        })
    },

    // 更新用户信息
    updateUser(id, data) {
        return request({
            url: `/users/${id}`,
            method: 'put',
            data
        })
    },

    // 删除用户
    deleteUser(id) {
        return request({
            url: `/users/${id}`,
            method: 'delete'
        })
    },

    // 根据角色查询用户
    getUsersByRole(role) {
        return request({
            url: `/users/role/${role}`,
            method: 'get'
        })
    },

    // 根据状态查询用户
    getUsersByStatus(status) {
        return request({
            url: `/users/status/${status}`,
            method: 'get'
        })
    },

    // 根据用户名查询用户
    getUserByUsername(username) {
        return request({
            url: `/users/username/${username}`,
            method: 'get'
        })
    },

    // 搜索用户（组合查询 - 在客户端过滤）
    async searchUsers(params) {
        try {
            // 先获取所有用户
            const response = await this.getAllUsers()
            if (response.data?.success) {
                let users = response.data.data || []

                // 应用过滤条件
                if (params.username) {
                    users = users.filter(user =>
                        user.username && user.username.toLowerCase().includes(params.username.toLowerCase())
                    )
                }

                if (params.role) {
                    users = users.filter(user => user.role === params.role)
                }

                if (params.status !== undefined && params.status !== null) {
                    users = users.filter(user => user.status === params.status)
                }

                // 分页处理
                const start = (params.page - 1) * params.pageSize
                const end = start + params.pageSize
                const paginatedUsers = users.slice(start, end)

                return {
                    data: {
                        success: true,
                        data: paginatedUsers,
                        total: users.length,
                        page: params.page,
                        pageSize: params.pageSize
                    }
                }
            }
            return response
        } catch (error) {
            throw error
        }
    }
}