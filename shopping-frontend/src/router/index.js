import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { ROLE_ROUTE_MAP } from '@/utils/constants'

// 导入路由模块
import adminRoutes from './adminRoutes.js'
import userRoutes from './userRoutes.js'
// import customerRoutes from './customerRoutes.js'
import authRoutes from './authRoutes.js'

// 公共路由
const commonRoutes = [
    // 重定向
    {
        path: '/',
        redirect: '/login'
    },
    // 错误页面
    {
        path: '/404',
        name: 'NotFound',
        component: () => import('@/views/common/NotFound.vue')
    },
    {
        path: '/403',
        name: 'Forbidden',
        component: () => import('@/views/common/Forbidden.vue')
    },
    {
        path: '/500',
        name: 'ServerError',
        component: () => import('@/views/common/ServerError.vue')
    },
    // 捕获所有未定义的路由
    {
        path: '/:pathMatch(.*)*',
        redirect: '/404'
    }
]

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [
        ...authRoutes,
        ...adminRoutes,
        ...userRoutes,
        // ...customerRoutes,
        ...commonRoutes
    ]
})

// 路由守卫
router.beforeEach((to, from, next) => {
    const authStore = useAuthStore()
    const isAuthenticated = authStore.isAuthenticated
    const userRole = authStore.userRole

    // 公共页面无需认证
    if (to.meta.public) {
        next()
        return
    }

    // 检查是否已认证
    if (!isAuthenticated) {
        // 记录原始目标路径，登录后跳转
        if (to.path !== '/login') {
            next({
                path: '/login',
                query: { redirect: to.fullPath }
            })
        } else {
            next()
        }
        return
    }

    // 检查角色权限
    if (to.meta.roles && userRole) {
        const requiredRoles = to.meta.roles
        const userRoleUpper = userRole.toUpperCase()

        // 检查用户角色是否在要求的角色列表中
        if (!requiredRoles.some(role =>
            role.toUpperCase() === userRoleUpper ||
            role.toUpperCase() === `ROLE_${userRoleUpper}`
        )) {
            ElMessage.error('权限不足，无法访问该页面')
            next('/403')
            return
        }
    }

    // 避免无限重定向：只有当用户访问错误的角色路径时才重定向
    if (userRole && ROLE_ROUTE_MAP[userRole.toUpperCase()]) {
        const expectedBasePath = ROLE_ROUTE_MAP[userRole.toUpperCase()]

        // 如果用户访问的不是其角色对应的路径，且不是错误页面
        if (!to.path.startsWith(expectedBasePath) &&
            !to.path.startsWith('/403') &&
            !to.path.startsWith('/404')) {

            // 检查用户是否试图访问其他角色的路径
            const isTryingOtherRolePath = Object.values(ROLE_ROUTE_MAP)
                .filter(path => path !== expectedBasePath)
                .some(path => to.path.startsWith(path))

            if (isTryingOtherRolePath) {
                console.log(`用户角色${userRole}试图访问${to.path}，重定向到${expectedBasePath}`)
                next(expectedBasePath)
                return
            }
        }
    }

    next()
})

export default router