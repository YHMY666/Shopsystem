// 订单状态常量
export const ORDER_STATUS = {
    PENDING: 0,      // 待支付
    PAID: 1,         // 已支付
    SHIPPED: 2,      // 已发货
    DELIVERED: 3,    // 已送达
    COMPLETED: 4,    // 已完成
    CANCELLED: 5,    // 已取消
    REFUNDED: 6      // 已退款
}

export const ORDER_STATUS_MAP = {
    0: { text: '待支付', color: 'warning' },
    1: { text: '已支付', color: 'primary' },
    2: { text: '已发货', color: 'info' },
    3: { text: '已送达', color: 'success' },
    4: { text: '已完成', color: 'success' },
    5: { text: '已取消', color: 'danger' },
    6: { text: '已退款', color: 'danger' }
}

// 用户角色常量
export const USER_ROLES = {
    ADMIN: 'ADMIN',
    USER: 'USER',
    CUSTOMER: 'CUSTOMER'
}

// 路由权限映射
export const ROLE_ROUTE_MAP = {
    ADMIN: '/admin',
    USER: '/user',
    CUSTOMER: '/customer'
}

// 导航菜单配置
export const NAV_MENUS = {
    ADMIN: [
        { path: '/admin/dashboard', name: '仪表板', icon: 'DataBoard' },
        { path: '/admin/users', name: '用户管理', icon: 'User' },
        { path: '/admin/products', name: '商品管理', icon: 'Goods' },
        { path: '/admin/orders', name: '订单管理', icon: 'Document' },
        { path: '/admin/statistics', name: '数据统计', icon: 'PieChart' }
    ],

    USER: [
        { path: '/user/home', name: '首页', icon: 'HomeFilled' },
        { path: '/user/products', name: '商品浏览', icon: 'ShoppingBag' },
        { path: '/user/cart', name: '购物车', icon: 'ShoppingCart' },
        { path: '/user/orders', name: '我的订单', icon: 'Tickets' },
        { path: '/user/profile', name: '个人中心', icon: 'User' }
    ],

    CUSTOMER: [
        { path: '/customer/dashboard', name: '仪表板', icon: 'DataBoard' },
        { path: '/customer/products', name: '我的商品', icon: 'Goods' },
        { path: '/customer/orders', name: '订单管理', icon: 'Document' },
        { path: '/customer/statistics', name: '销售统计', icon: 'PieChart' }
    ]
}


// 角色中文名称
export const ROLE_NAMES = {
    'ADMIN': '管理员',
    'CUSTOMER': '卖家',
    'USER': '买家'
}


// 商品状态
export const PRODUCT_STATUS = {
    0: { text: '下架', color: 'info' },
    1: { text: '上架', color: 'success' }
}

// 用户状态
export const USER_STATUS = {
    0: { text: '禁用', color: 'danger' },
    1: { text: '启用', color: 'success' }
}