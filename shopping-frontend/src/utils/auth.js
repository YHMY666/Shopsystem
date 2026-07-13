// 检查token是否过期
export const isTokenExpired = (token) => {
    if (!token) return true

    try {
        // 注意：您的token格式是JWT，需要正确解析
        const payload = JSON.parse(atob(token.split('.')[1]))
        const currentTime = Date.now() / 1000
        return payload.exp < currentTime
    } catch (error) {
        console.error('解析token失败:', error)
        return true
    }
}

// 获取用户信息从token
export const getUserFromToken = (token) => {
    if (!token) return null

    try {
        const payload = JSON.parse(atob(token.split('.')[1]))
        console.log('token payload:', payload) // 调试用

        // 根据实际token内容调整字段名
        return {
            userId: payload.userId || payload.sub, // 检查token中是否有userId字段
            username: payload.username || payload.sub,
            role: payload.role
        }
    } catch (error) {
        console.error('解析token失败:', error)
        return null
    }
}

// 检查用户角色
export const hasRole = (userRole, requiredRole) => {
    if (!userRole || !requiredRole) return false

    // 角色权限层级（从高到低）
    const roleHierarchy = {
        'ADMIN': 3,
        'CUSTOMER': 2,
        'USER': 1
    }

    const userRoleLevel = roleHierarchy[userRole.toUpperCase()]
    const requiredRoleLevel = roleHierarchy[requiredRole.toUpperCase()]

    // 确保角色在层级中
    if (!userRoleLevel || !requiredRoleLevel) return false

    return userRoleLevel >= requiredRoleLevel
}

// 检查是否有任一角色
export const hasAnyRole = (userRole, requiredRoles) => {
    if (!userRole || !requiredRoles || !Array.isArray(requiredRoles)) return false
    return requiredRoles.some(role => hasRole(userRole, role))
}

// 获取当前用户ID（辅助函数）
export const getCurrentUserId = () => {
    const userStr = localStorage.getItem('user')
    if (!userStr) return null

    try {
        const user = JSON.parse(userStr)
        return user.id || null
    } catch (error) {
        console.error('解析用户信息失败:', error)
        return null
    }
}

// 获取当前用户角色（辅助函数）
export const getCurrentUserRole = () => {
    const userStr = localStorage.getItem('user')
    if (!userStr) return null

    try {
        const user = JSON.parse(userStr)
        return user.role || null
    } catch (error) {
        console.error('解析用户信息失败:', error)
        return null
    }
}