<template>
  <div class="orders-page">
    <!-- 面包屑导航 -->
    <div class="breadcrumb">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/user/home' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item>我的订单</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <!-- 订单状态筛选 -->
    <div class="status-tabs">
      <div
          class="status-tab"
          :class="{ active: activeStatus === null }"
          @click="activeStatus = null"
      >
        全部
      </div>
      <div
          class="status-tab"
          v-for="status in orderStatuses"
          :key="status.value"
          :class="{ active: activeStatus === status.value }"
          @click="activeStatus = status.value"
      >
        {{ status.label }}
        <span class="count" v-if="getStatusCount(status.value) > 0">
          {{ getStatusCount(status.value) }}
        </span>
      </div>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <el-skeleton :rows="5" animated />
    </div>

    <!-- 订单列表 -->
    <div class="orders-list" v-else>
      <div v-if="filteredOrders.length > 0">
        <div class="order-item" v-for="order in filteredOrders" :key="order.id">
          <el-card>
            <!-- 订单头部 -->
            <div class="order-header">
              <div class="order-info">
                <span class="order-no">订单号: {{ order.orderNo || 'N/A' }}</span>
                <span class="order-time">下单时间: {{ formatDate(order.createdTime) }}</span>
              </div>
              <div class="order-status">
                <el-tag :type="getStatusType(order.status)">
                  {{ getStatusText(order.status) }}
                </el-tag>
              </div>
            </div>

            <!-- 订单商品 -->
            <div class="order-products">
              <div class="product-item" v-for="item in order.items" :key="item.id">
                <div class="product-image">
                  <img :src="getProductImage(item)" :alt="item.productName" />
                </div>
                <div class="product-info">
                  <h4 class="product-name">{{ item.productName }}</h4>
                  <p class="product-spec" v-if="item.specification">{{ item.specification }}</p>
                </div>
                <div class="product-price">¥{{ Number(item.productPrice)?.toFixed(2) }}</div>
                <div class="product-quantity">×{{ item.quantity }}</div>
                <div class="product-subtotal">¥{{ (Number(item.productPrice) * item.quantity)?.toFixed(2) }}</div>
              </div>
            </div>

            <!-- 订单统计 -->
            <div class="order-summary">
              <div class="summary-info">
                <div class="total-amount">
                  合计: <span class="amount">¥{{ Number(order.totalAmount)?.toFixed(2) }}</span>
                </div>
                <div class="product-count">
                  共{{ getTotalQuantity(order) }}件商品
                </div>
              </div>
              <div class="order-actions">
                <el-button
                    v-if="order.status === 0"
                    type="primary"
                    size="small"
                    @click="payOrder(order)"
                >
                  去支付
                </el-button>
                <el-button
                    v-if="order.status === 2"
                    type="success"
                    size="small"
                    @click="confirmReceipt(order)"
                >
                  确认收货
                </el-button>
                <el-button
                    v-if="[0, 1, 2].includes(order.status)"
                    type="warning"
                    size="small"
                    plain
                    @click="cancelOrder(order)"
                >
                  取消订单
                </el-button>
                <el-button
                    type="info"
                    size="small"
                    plain
                    @click="viewOrderDetail(order.id)"
                >
                  订单详情
                </el-button>
                <el-button
                    v-if="order.status === 3"
                    type="success"
                    size="small"
                    plain
                    @click="buyAgain(order)"
                >
                  再次购买
                </el-button>
                <el-button
                    v-if="order.status === 3"
                    type="primary"
                    size="small"
                    plain
                    @click="applyAfterSales(order)"
                >
                  申请售后
                </el-button>
              </div>
            </div>
          </el-card>
        </div>

        <!-- 分页 -->
        <div class="pagination-wrapper">
          <CommonPagination
              v-model:current-page="pagination.currentPage"
              v-model:page-size="pagination.pageSize"
              :total="pagination.total"
              @current-change="handlePageChange"
              @size-change="handleSizeChange"
          />
        </div>
      </div>

      <!-- 空状态 -->
      <div class="empty-state" v-else>
        <el-empty description="暂无订单">
          <template #image>
            <el-icon :size="100"><Document /></el-icon>
          </template>
        </el-empty>
        <div class="empty-actions">
          <el-button type="primary" @click="goToProducts">去逛逛</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Document } from '@element-plus/icons-vue'
import CommonPagination from '@/components/common/Pagination.vue'
import { orderApi } from '@/api/order'
import { orderItemApi } from '@/api/orderItem'
import { useAuthStore } from '@/stores/auth'
import { cartApi } from '@/api/cart'

const router = useRouter()
const authStore = useAuthStore()

// 数据
const orders = ref([])
const activeStatus = ref(null)
const loading = ref(false)

const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 订单状态
const orderStatuses = [
  { value: 0, label: '待支付' },
  { value: 1, label: '已支付' },
  { value: 2, label: '已发货' },
  { value: 3, label: '已完成' },
  { value: 4, label: '已取消' }
]

// 计算属性
const filteredOrders = computed(() => {
  let filtered = orders.value

  if (activeStatus.value !== null) {
    filtered = filtered.filter(order => order.status === activeStatus.value)
  }

  // 分页处理
  const start = (pagination.currentPage - 1) * pagination.pageSize
  const end = start + pagination.pageSize
  return filtered.slice(start, end)
})

// 方法
const getStatusType = (status) => {
  const types = {
    0: 'warning',  // 待支付
    1: 'primary',  // 已支付
    2: 'info',     // 已发货
    3: 'success',  // 已完成
    4: 'danger'    // 已取消
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    0: '待支付',
    1: '已支付',
    2: '已发货',
    3: '已完成',
    4: '已取消'
  }
  return texts[status] || '未知状态'
}

const getStatusCount = (status) => {
  return orders.value.filter(order => order.status === status).length
}

const getProductImage = (item) => {
  return item.product?.image || 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=60&h=60'
}

const getTotalQuantity = (order) => {
  return order.items?.reduce((sum, item) => sum + (item.quantity || 0), 0) || 0
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  try {
    const date = new Date(dateString)
    return date.toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit',
      second: '2-digit'
    }).replace(/\//g, '-')
  } catch (error) {
    return dateString
  }
}

const payOrder = async (order) => {
  try {
    await ElMessageBox.confirm('确认支付订单吗？', '支付确认', {
      type: 'warning'
    })

    const response = await orderApi.updateStatus(order.id, 1)
    if (response.data?.success) {
      ElMessage.success('支付成功')
      loadOrders() // 重新加载订单
    } else {
      ElMessage.error(response.data?.message || '支付失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('支付失败: ' + (error.response?.data?.message || error.message))
    }
  }
}

const confirmReceipt = async (order) => {
  try {
    await ElMessageBox.confirm('确认收到商品了吗？', '确认收货', {
      type: 'warning'
    })

    const response = await orderApi.updateStatus(order.id, 3)
    if (response.data?.success) {
      ElMessage.success('确认收货成功')
      loadOrders() // 重新加载订单
    } else {
      ElMessage.error(response.data?.message || '确认收货失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败: ' + (error.response?.data?.message || error.message))
    }
  }
}

const cancelOrder = async (order) => {
  try {
    await ElMessageBox.confirm('确定要取消订单吗？', '取消确认', {
      type: 'warning'
    })

    const response = await orderApi.updateStatus(order.id, 4)
    if (response.data?.success) {
      ElMessage.success('订单已取消')
      loadOrders() // 重新加载订单
    } else {
      ElMessage.error(response.data?.message || '取消失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消失败: ' + (error.response?.data?.message || error.message))
    }
  }
}

const viewOrderDetail = (orderId) => {
  router.push(`/user/orders/${orderId}`)
}

const buyAgain = async (order) => {
  try {
    // 检查用户是否登录
    if (!authStore.user) {
      ElMessage.warning('请先登录')
      router.push('/login')
      return
    }

    const userId = authStore.user.id

    // 将订单中的所有商品重新加入购物车
    for (const item of order.items) {
      await cartApi.addToCart(userId, item.productId, item.quantity)
    }

    ElMessage.success('商品已加入购物车')
    router.push('/user/cart')
  } catch (error) {
    console.error('再次购买失败:', error)
    ElMessage.error('再次购买失败: ' + (error.response?.data?.message || error.message))
  }
}

const applyAfterSales = (order) => {
  ElMessage.info('售后功能开发中...')
}

const goToProducts = () => {
  router.push('/user/products')
}

const handlePageChange = (page) => {
  pagination.currentPage = page
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  pagination.currentPage = 1
}

const loadOrders = async () => {
  loading.value = true

  try {
    if (!authStore.user) {
      ElMessage.warning('请先登录')
      router.push('/login')
      return
    }

    const userId = authStore.user.id

    console.log('正在请求订单，用户ID:', userId)

    // 调用API
    const response = await orderApi.getByUserIdWithItems(userId)

    console.log('订单API响应:', response)

    // 直接使用响应数据（后端返回的是数组）
    if (Array.isArray(response.data)) {
      orders.value = response.data
    } else {
      // 如果响应不是数组，尝试从可能的包装结构中提取
      orders.value = response.data?.data || response.data || []
    }

    console.log('处理后的订单数据:', orders.value)

    // 确保订单项字段正确映射（后端使用orderItems，前端使用items）
    orders.value.forEach(order => {
      // 如果后端返回orderItems，映射到items
      if (order.orderItems && !order.items) {
        order.items = order.orderItems
        delete order.orderItems
      }

      // 确保总金额是数字
      order.totalAmount = Number(order.totalAmount) || 0

      // 确保订单项存在且格式化
      if (order.items && Array.isArray(order.items)) {
        order.items.forEach(item => {
          item.productPrice = Number(item.productPrice) || 0
          item.quantity = Number(item.quantity) || 1

          // 计算小计
          item.subtotal = (item.productPrice * item.quantity) || 0
        })
      } else {
        order.items = []
      }
    })

    // 按创建时间倒序排序
    orders.value.sort((a, b) => new Date(b.createdTime) - new Date(a.createdTime))

    pagination.total = orders.value.length
    ElMessage.success(`成功加载 ${orders.value.length} 个订单`)
  } catch (error) {
    console.error('加载订单失败:', error)
    console.error('错误详情:', error.response?.data || error.message)
    ElMessage.error('加载订单失败: ' + (error.response?.data?.message || error.message))
    orders.value = []
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped lang="scss">
.orders-page {
  padding: 20px;

  .breadcrumb {
    margin-bottom: 24px;
  }

  .status-tabs {
    display: flex;
    background: white;
    border-radius: 8px;
    margin-bottom: 20px;
    padding: 8px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);

    .status-tab {
      flex: 1;
      text-align: center;
      padding: 12px 0;
      cursor: pointer;
      border-radius: 4px;
      transition: all 0.3s;
      position: relative;

      &:hover {
        background-color: var(--background-color);
      }

      &.active {
        background-color: var(--primary-color);
        color: white;
        font-weight: bold;
      }

      .count {
        position: absolute;
        top: -6px;
        right: 8px;
        background-color: var(--danger-color);
        color: white;
        font-size: 12px;
        padding: 2px 6px;
        border-radius: 10px;
        min-width: 20px;
        text-align: center;
      }
    }
  }

  .loading-container {
    padding: 40px 0;
  }

  .orders-list {
    .order-item {
      margin-bottom: 20px;

      .el-card {
        .order-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          padding-bottom: 16px;
          border-bottom: 1px solid var(--border-color);
          margin-bottom: 16px;

          .order-info {
            .order-no {
              font-weight: bold;
              color: var(--text-primary);
              margin-right: 20px;
            }

            .order-time {
              color: var(--text-secondary);
              font-size: 14px;
            }
          }
        }

        .order-products {
          .product-item {
            display: flex;
            align-items: center;
            padding: 16px 0;
            border-bottom: 1px solid var(--border-color-light);

            &:last-child {
              border-bottom: none;
            }

            .product-image {
              width: 60px;
              height: 60px;
              border-radius: 4px;
              overflow: hidden;
              margin-right: 16px;

              img {
                width: 100%;
                height: 100%;
                object-fit: cover;
              }
            }

            .product-info {
              flex: 1;

              .product-name {
                margin: 0 0 4px;
                font-size: 14px;
                color: var(--text-primary);
              }

              .product-spec {
                margin: 0;
                font-size: 12px;
                color: var(--text-secondary);
              }
            }

            .product-price,
            .product-quantity,
            .product-subtotal {
              width: 80px;
              text-align: center;
            }

            .product-price {
              font-size: 14px;
              color: var(--text-secondary);
            }

            .product-quantity {
              font-size: 14px;
              color: var(--text-secondary);
            }

            .product-subtotal {
              font-size: 16px;
              color: var(--primary-color);
              font-weight: bold;
            }
          }
        }

        .order-summary {
          display: flex;
          justify-content: space-between;
          align-items: center;
          padding-top: 16px;
          border-top: 1px solid var(--border-color);
          margin-top: 16px;

          .summary-info {
            .total-amount {
              font-size: 16px;
              color: var(--text-primary);
              margin-bottom: 4px;

              .amount {
                font-size: 20px;
                color: var(--primary-color);
                font-weight: bold;
              }
            }

            .product-count {
              font-size: 14px;
              color: var(--text-secondary);
            }
          }

          .order-actions {
            display: flex;
            gap: 8px;
          }
        }
      }
    }

    .pagination-wrapper {
      margin-top: 30px;
      display: flex;
      justify-content: center;
    }

    .empty-state {
      text-align: center;
      padding: 60px 0;
      background: white;
      border-radius: 8px;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);

      .empty-actions {
        margin-top: 20px;
      }
    }
  }
}

@media (max-width: 768px) {
  .orders-page {
    padding: 16px;

    .status-tabs {
      flex-wrap: wrap;

      .status-tab {
        flex: 0 0 33.333%;
        padding: 8px 0;
        font-size: 14px;
      }
    }

    .orders-list {
      .order-item {
        .el-card {
          .order-header {
            flex-direction: column;
            align-items: flex-start;
            gap: 8px;
          }

          .order-products {
            .product-item {
              flex-wrap: wrap;

              .product-image {
                width: 50px;
                height: 50px;
                margin-right: 12px;
              }

              .product-info {
                flex: 1;
                min-width: 200px;
              }

              .product-price,
              .product-quantity,
              .product-subtotal {
                width: 100%;
                text-align: left;
                margin-top: 4px;

                &::before {
                  content: attr(data-label);
                  color: var(--text-secondary);
                  margin-right: 8px;
                }
              }
            }
          }

          .order-summary {
            flex-direction: column;
            align-items: stretch;
            gap: 16px;

            .order-actions {
              justify-content: flex-start;
              flex-wrap: wrap;
            }
          }
        }
      }
    }
  }
}
</style>