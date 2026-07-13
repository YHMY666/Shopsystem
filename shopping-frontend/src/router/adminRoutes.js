import AdminLayout from '@/components/layout/AdminLayout.vue'

export default [
    {
        path: '/admin',
        component: AdminLayout,
        meta: { roles: ['ADMIN'] },
        children: [
            // {
            //     path: 'dashboard',
            //     name: 'AdminDashboard',
            //     component: () => import('@/views/admin/Dashboard.vue')
            // },
            {
                path: 'users',
                name: 'UserManagement',
                component: () => import('@/views/admin/UserManagement.vue')
            },
            {
                path: 'products',
                name: 'ProductManagement',
                component: () => import('@/views/admin/ProductManagement.vue')
            },
            {
                path: 'orders',
                name: 'OrderManagement',
                component: () => import('@/views/admin/OrderManagement.vue')
            },
            // {
            //     path: 'statistics',
            //     name: 'Statistics',
            //     component: () => import('@/views/admin/Statistics.vue')
            // },
            // {
            //     path: '',
            //     redirect: 'users'
            // }
        ]
    }
]