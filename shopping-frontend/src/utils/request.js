import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

// 创建axios实例 - 注意：后端Controller已经有/api前缀了
const request = axios.create({
    baseURL: import.meta.env.VITE_APP_API_URL || 'http://localhost:8080', // 注意：去掉/api
    timeout: 10000,
    headers: {
        'Content-Type': 'application/json'
    }
})

// 请求拦截器
request.interceptors.request.use(
    config => {
        // 添加token到请求头
        const token = localStorage.getItem('token')
        if (token) {
            config.headers.Authorization = `Bearer ${token}`
        }
        console.log('请求:', config.method, config.url, config.data)
        return config
    },
    error => {
        return Promise.reject(error)
    }
)

// 响应拦截器
request.interceptors.response.use(
    response => {
        console.log('响应:', response.config.url, response.data)
        return response  // 返回完整响应对象
    },
    error => {
        // 统一错误处理
        if (error.response) {
            const { status, data } = error.response
            console.error('API错误:', status, data)

            switch (status) {
                case 401:
                    ElMessage.error('登录已过期，请重新登录')
                    localStorage.removeItem('token')
                    localStorage.removeItem('user')
                    router.push('/login')
                    break
                case 403:
                    ElMessage.error('没有权限访问该资源')
                    break
                case 404:
                    ElMessage.error('请求的资源不存在')
                    break
                case 500:
                    // 显示服务器返回的具体错误信息
                    const errorMsg = data?.message ||
                        (typeof data === 'string' ? data : '服务器内部错误')
                    ElMessage.error(`服务器错误: ${errorMsg}`)
                    break
                default:
                    ElMessage.error(data?.message || '请求失败')
            }
        } else if (error.request) {
            ElMessage.error('网络异常，请检查网络连接')
        } else {
            ElMessage.error('请求配置错误')
        }

        return Promise.reject(error)
    }
)

export default request