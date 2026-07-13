import AuthLayout from '@/layouts/AuthLayout.vue'

export default [
    {
        path: '/login',
        name: 'Login',
        meta: { public: true },
        component: () => import('@/views/auth/Login.vue')
    },
    {
        path: '/register',
        name: 'Register',
        meta: { public: true },
        component: () => import('@/views/auth/Register.vue')
    }
]