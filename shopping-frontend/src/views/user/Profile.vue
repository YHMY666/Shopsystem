<template>
  <div class="profile-page">
    <!-- 面包屑导航 -->
    <div class="breadcrumb">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/user/home' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item>个人中心</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <div class="profile-container">
      <!-- 侧边栏 -->
      <div class="profile-sidebar">
        <div class="user-info">
          <div class="user-avatar">
            <el-avatar :size="80" :src="user.avatar" />
          </div>
          <div class="user-details">
            <h3 class="user-name">{{ user.username }}</h3>
            <p class="user-role">{{ getRoleText(user.role) }}</p>
            <p class="user-email">{{ user.email }}</p>
            <p class="user-phone" v-if="user.phone">{{ user.phone }}</p>
          </div>
        </div>

        <div class="sidebar-menu">
          <div
              class="menu-item"
              v-for="item in menuItems"
              :key="item.id"
              :class="{ active: activeMenu === item.id }"
              @click="activeMenu = item.id"
          >
            <el-icon><component :is="item.icon" /></el-icon>
            <span>{{ item.name }}</span>
          </div>
        </div>
      </div>

      <!-- 主要内容 -->
      <div class="profile-content">
        <!-- 基本信息 -->
        <div v-if="activeMenu === 'info'" class="info-section">
          <el-card>
            <template #header>
              <h3>基本信息</h3>
            </template>
            <el-form :model="userForm" :rules="rules" ref="infoFormRef" label-width="100px">
              <el-form-item label="用户名" prop="username">
                <el-input v-model="userForm.username" />
              </el-form-item>
              <el-form-item label="邮箱" prop="email">
                <el-input v-model="userForm.email" />
              </el-form-item>
              <el-form-item label="手机号" prop="phone">
                <el-input v-model="userForm.phone" />
              </el-form-item>
              <el-form-item label="用户角色">
                <el-tag :type="getRoleType(user.role)">
                  {{ getRoleText(user.role) }}
                </el-tag>
              </el-form-item>
              <el-form-item label="账号状态">
                <el-tag :type="user.status === 1 ? 'success' : 'danger'">
                  {{ user.status === 1 ? '正常' : '禁用' }}
                </el-tag>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="saveUserInfo" :loading="saving">
                  保存修改
                </el-button>
                <el-button @click="resetUserInfo">重置</el-button>
              </el-form-item>
            </el-form>
          </el-card>
        </div>

        <!-- 订单统计 -->
        <div v-if="activeMenu === 'orders'" class="orders-section">
          <el-card>
            <template #header>
              <h3>我的订单</h3>
            </template>
            <div class="order-stats">
              <div class="stat-item">
                <div class="stat-value">{{ orderStats.total || 0 }}</div>
                <div class="stat-label">全部订单</div>
              </div>
              <div class="stat-item">
                <div class="stat-value">{{ orderStats.pendingPayment || 0 }}</div>
                <div class="stat-label">待付款</div>
              </div>
              <div class="stat-item">
                <div class="stat-value">{{ orderStats.pendingDelivery || 0 }}</div>
                <div class="stat-label">待发货</div>
              </div>
              <div class="stat-item">
                <div class="stat-value">{{ orderStats.pendingReceipt || 0 }}</div>
                <div class="stat-label">待收货</div>
              </div>
              <div class="stat-item">
                <div class="stat-value">{{ orderStats.completed || 0 }}</div>
                <div class="stat-label">已完成</div>
              </div>
            </div>
            <div class="order-actions">
              <el-button type="primary" @click="goToOrders">查看全部订单</el-button>
              <el-button @click="goToRecentOrders">最近订单</el-button>
            </div>
          </el-card>
        </div>

        <!-- 账户安全 -->
        <div v-else-if="activeMenu === 'security'" class="security-section">
          <el-card>
            <template #header>
              <h3>账户安全</h3>
            </template>
            <div class="security-items">
              <div class="security-item">
                <div class="item-info">
                  <h4>登录状态</h4>
                  <p>当前已登录</p>
                </div>
                <el-button type="text" @click="logout">退出登录</el-button>
              </div>
              <div class="security-item">
                <div class="item-info">
                  <h4>账号注册时间</h4>
                  <p>{{ formatDate(user.createdTime) }}</p>
                </div>
              </div>
              <div class="security-item">
                <div class="item-info">
                  <h4>最后更新</h4>
                  <p>{{ formatDate(user.updatedTime) }}</p>
                </div>
              </div>
              <div class="security-item">
                <div class="item-info">
                  <h4>账号信息</h4>
                  <p>用户ID: {{ user.id }}</p>
                </div>
              </div>
            </div>
          </el-card>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  User,
  ShoppingCart,
  Setting
} from '@element-plus/icons-vue'
import { userApi } from '@/api/user'
import { orderApi } from '@/api/order'
import { authApi } from '@/api/auth'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

// 用户数据
const user = ref({
  id: null,
  username: '',
  email: '',
  phone: '',
  role: 'user',
  status: 1,
  createdTime: '',
  updatedTime: ''
})

// 菜单项
const menuItems = [
  { id: 'info', name: '基本信息', icon: User },
  { id: 'orders', name: '我的订单', icon: ShoppingCart },
  { id: 'security', name: '账户安全', icon: Setting }
]

const activeMenu = ref('info')
const saving = ref(false)

// 订单统计
const orderStats = reactive({
  total: 0,
  pendingPayment: 0,
  pendingDelivery: 0,
  pendingReceipt: 0,
  completed: 0
})

// 用户表单
const infoFormRef = ref()
const userForm = reactive({
  username: '',
  email: '',
  phone: ''
})

// 验证规则
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度在2-20个字符之间', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号格式', trigger: 'blur' }
  ]
}

// 方法
const getRoleText = (role) => {
  const texts = {
    'admin': '管理员',
    'customer': '卖家',
    'user': '买家'
  }
  return texts[role] || '用户'
}

const getRoleType = (role) => {
  const types = {
    'admin': 'danger',
    'customer': 'warning',
    'user': 'success'
  }
  return types[role] || 'info'
}

const formatDate = (dateString) => {
  if (!dateString) return '--'
  try {
    const date = new Date(dateString)
    return date.toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit'
    }).replace(/\//g, '-')
  } catch (error) {
    return dateString
  }
}

const saveUserInfo = async () => {
  if (!infoFormRef.value) return

  try {
    const valid = await infoFormRef.value.validate()
    if (!valid) return

    saving.value = true

    // 只更新允许用户修改的字段
    const updateData = {
      username: userForm.username,
      email: userForm.email,
      phone: userForm.phone
    }

    const response = await userApi.updateUser(user.value.id, updateData)

    if (response.data?.success) {
      // 更新本地用户数据
      Object.assign(user.value, updateData)
      userForm.username = user.value.username
      userForm.email = user.value.email
      userForm.phone = user.value.phone

      // 更新store中的用户信息
      if (authStore.user) {
        authStore.user = { ...authStore.user, ...updateData }
      }

      ElMessage.success('保存成功')
    } else {
      ElMessage.error(response.data?.message || '保存失败')
    }
  } catch (error) {
    console.error('保存用户信息失败:', error)
    ElMessage.error('保存失败: ' + (error.response?.data?.message || error.message))
  } finally {
    saving.value = false
  }
}

const resetUserInfo = () => {
  Object.assign(userForm, {
    username: user.value.username,
    email: user.value.email,
    phone: user.value.phone
  })
}

const goToOrders = () => {
  router.push('/user/orders')
}

const goToRecentOrders = () => {
  router.push('/user/orders')
}

const logout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '退出确认', {
      type: 'warning'
    })

    // 调用登出API
    const response = await authApi.logout()

    if (response.data?.success) {
      // 清除本地用户状态
      authStore.clearUserInfo()

      ElMessage.success('已退出登录')
      router.push('/login')
    } else {
      ElMessage.error(response.data?.message || '退出失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('退出失败: ' + (error.response?.data?.message || error.message))
    }
  }
}

const loadUserData = async () => {
  try {
    // 从store获取当前用户ID，如果没有则重定向到登录页
    if (!authStore.user) {
      ElMessage.warning('请先登录')
      router.push('/login')
      return
    }

    const userId = authStore.user.id

    // 获取用户信息
    const userResponse = await userApi.getUserById(userId)

    if (userResponse.data?.success) {
      const userData = userResponse.data.data

      user.value = {
        id: Number(userData.id),
        username: userData.username || '',
        email: userData.email || '',
        phone: userData.phone || '',
        role: userData.role || 'user',
        status: Number(userData.status) || 0,
        createdTime: userData.createdTime || userData.created_time || '',
        updatedTime: userData.updatedTime || userData.updated_time || ''
      }

      // 初始化表单数据
      resetUserInfo()

      // 加载订单统计
      loadOrderStats()
    } else {
      ElMessage.error(userResponse.data?.message || '加载用户信息失败')
      router.push('/login')
    }
  } catch (error) {
    console.error('加载用户数据失败:', error)

    // 如果未登录，跳转到登录页
    if (error.response?.status === 401 || error.response?.status === 403) {
      ElMessage.warning('请先登录')
      router.push('/login')
    } else {
      ElMessage.error('加载用户数据失败: ' + (error.response?.data?.message || error.message))
    }
  }
}

const loadOrderStats = async () => {
  try {
    const userId = authStore.user.id

    // 获取用户所有订单
    const response = await orderApi.getByUserId(userId)

    if (response.data?.success) {
      const orders = response.data.data || []

      // 统计不同状态的订单数量
      orderStats.total = orders.length
      orderStats.pendingPayment = orders.filter(order => Number(order.status) === 0).length
      orderStats.pendingDelivery = orders.filter(order => Number(order.status) === 1).length
      orderStats.pendingReceipt = orders.filter(order => Number(order.status) === 2).length
      orderStats.completed = orders.filter(order => Number(order.status) === 3).length
    } else {
      // 使用默认值
      orderStats.total = 0
      orderStats.pendingPayment = 0
      orderStats.pendingDelivery = 0
      orderStats.pendingReceipt = 0
      orderStats.completed = 0
    }
  } catch (error) {
    console.error('加载订单统计失败:', error)
    // 使用默认值
    orderStats.total = 0
    orderStats.pendingPayment = 0
    orderStats.pendingDelivery = 0
    orderStats.pendingReceipt = 0
    orderStats.completed = 0
  }
}

onMounted(() => {
  loadUserData()
})
</script>

<style scoped lang="scss">
.profile-page {
  padding: 20px;

  .breadcrumb {
    margin-bottom: 24px;
  }

  .profile-container {
    display: flex;
    gap: 24px;

    @media (max-width: 992px) {
      flex-direction: column;
    }

    .profile-sidebar {
      width: 250px;
      flex-shrink: 0;

      @media (max-width: 992px) {
        width: 100%;
      }

      .user-info {
        background: white;
        border-radius: 8px;
        padding: 30px 20px;
        text-align: center;
        box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
        margin-bottom: 20px;

        .user-avatar {
          margin-bottom: 16px;
        }

        .user-details {
          .user-name {
            margin: 0 0 8px;
            font-size: 18px;
            color: var(--text-primary);
          }

          .user-role {
            margin: 0 0 4px;
            color: var(--primary-color);
            font-size: 14px;
          }

          .user-email, .user-phone {
            margin: 0 0 4px;
            color: var(--text-secondary);
            font-size: 14px;
          }
        }
      }

      .sidebar-menu {
        background: white;
        border-radius: 8px;
        box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);

        .menu-item {
          display: flex;
          align-items: center;
          padding: 16px 20px;
          cursor: pointer;
          transition: all 0.3s;
          border-left: 3px solid transparent;

          &:hover {
            background-color: var(--background-color);
            color: var(--primary-color);
          }

          &.active {
            background-color: #ecf5ff;
            color: var(--primary-color);
            border-left-color: var(--primary-color);
          }

          .el-icon {
            margin-right: 12px;
            font-size: 18px;
          }

          span {
            font-size: 14px;
          }
        }
      }
    }

    .profile-content {
      flex: 1;

      .el-card {
        margin-bottom: 20px;

        &:last-child {
          margin-bottom: 0;
        }

        h3 {
          margin: 0;
          font-size: 16px;
          color: var(--text-primary);
        }

        .order-stats {
          display: grid;
          grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
          gap: 20px;
          margin-bottom: 20px;

          .stat-item {
            background: #f5f7fa;
            border-radius: 8px;
            padding: 20px;
            text-align: center;
            cursor: pointer;
            transition: all 0.3s;

            &:hover {
              background: #e4e7ed;
              transform: translateY(-2px);
            }

            .stat-value {
              font-size: 28px;
              font-weight: bold;
              color: var(--primary-color);
              margin-bottom: 8px;
            }

            .stat-label {
              font-size: 14px;
              color: var(--text-secondary);
            }
          }
        }

        .order-actions {
          display: flex;
          gap: 12px;
        }

        .security-items {
          .security-item {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 20px 0;
            border-bottom: 1px solid var(--border-color-light);

            &:last-child {
              border-bottom: none;
            }

            .item-info {
              h4 {
                margin: 0 0 4px;
                font-size: 14px;
                color: var(--text-primary);
              }

              p {
                margin: 0;
                font-size: 12px;
                color: var(--text-secondary);
              }
            }
          }
        }
      }
    }
  }
}

@media (max-width: 768px) {
  .profile-page {
    padding: 16px;

    .profile-container {
      .profile-content {
        .order-stats {
          grid-template-columns: repeat(2, 1fr);
          gap: 16px;
        }

        .security-item {
          flex-direction: column;
          align-items: stretch;
          gap: 12px;

          .item-info {
            margin-bottom: 8px;
          }
        }
      }
    }
  }
}
</style>