import request from '@/utils/request'

export const authApi = {
    // 登录
    login(data) {
        return request({
            url: '/users/login',
            method: 'post',
            data
        })
    },

    // 注册
    register(data) {
        return request({
            url: '/users/register',
            method: 'post',
            data
        })
    },

    // 登出
    logout() {
        return request({
            url: '/users/logout',
            method: 'post'
        })
    }
}