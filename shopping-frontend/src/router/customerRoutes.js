// import CustomerLayout from '@/components/layout/CustomerLayout.vue'
//
// export default [
//     {
//         path: '/customer',
//         component: CustomerLayout,
//         meta: { roles: ['CUSTOMER'] },
//         children: [
//             {
//                 path: 'dashboard',
//                 name: 'CustomerDashboard',
//                 component: () => import('@/views/customer/Dashboard.vue')
//             },
//             {
//                 path: 'products',
//                 name: 'MyProducts',
//                 component: () => import('@/views/customer/MyProducts.vue')
//             },
//             {
//                 path: 'products/edit/:id?',
//                 name: 'ProductEdit',
//                 component: () => import('@/views/customer/ProductEdit.vue')
//             },
//             {
//                 path: 'orders',
//                 name: 'CustomerOrders',
//                 component: () => import('@/views/customer/Orders.vue')
//             },
//             {
//                 path: 'orders/:id',
//                 name: 'CustomerOrderDetail',
//                 component: () => import('@/views/customer/OrderDetail.vue')
//             },
//             {
//                 path: 'statistics',
//                 name: 'CustomerStatistics',
//                 component: () => import('@/views/customer/Statistics.vue')
//             },
//             {
//                 path: '',
//                 redirect: 'dashboard'
//             }
//         ]
//     }
// ]