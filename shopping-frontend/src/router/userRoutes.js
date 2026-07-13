import UserLayout from '@/components/layout/UserLayout.vue'

export default [
    {
        path: '/user',
        component: UserLayout,
        meta: { roles: ['USER'] },
        children: [
            {
                path: 'home',
                name: 'UserHome',
                component: () => import('@/views/user/Home.vue')
            },
            {
                path: 'products',
                name: 'Products',
                component: () => import('@/views/user/Products.vue')
            },
            {
                path: 'products/:id',
                name: 'ProductDetail',
                component: () => import('@/views/user/ProductDetail.vue')
            },
            {
                path: 'cart',
                name: 'Cart',
                component: () => import('@/views/user/Cart.vue')
            },
            {
                path: 'checkout',
                name: 'Checkout',
                component: () => import('@/views/user/Checkout.vue')
            },
            {
                path: 'orders',
                name: 'Orders',
                component: () => import('@/views/user/Order.vue')
            },
            {
                path: 'orders/:id',
                name: 'OrderDetail',
                component: () => import('@/views/user/OrderDetail.vue')
            },
            {
                path: 'profile',
                name: 'Profile',
                component: () => import('@/views/user/Profile.vue')
            },
            {
                path: '',
                redirect: 'home'
            }
        ]
    }
]