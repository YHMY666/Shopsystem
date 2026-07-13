<template>
  <div class="order-detail-page" v-if="order">
    <!-- 面包屑导航 -->
    <div class="breadcrumb">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/user/home' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item :to="{ path: '/user/orders' }">我的订单</el-breadcrumb-item>
        <el-breadcrumb-item>订单详情</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <!-- 订单状态 -->
    <div class="order-status-section">
      <div class="status-card">
        <div class="status-header">
          <h2>订单状态：{{ getStatusText(order.status) }}</h2>
          <el-tag :type="getStatusType(order.status)" size="large">
            {{ getStatusText(order.status) }}
          </el-tag>
        </div>
        <div class="status-timeline">
          <el-steps :active="getStepActive(order.status)" align-center>
            <el-step title="待支付" :description="formatDate(order.createdTime)" />
            <el-step title="已支付" :description="order.status >= 1 ? '已支付' : ''" />
            <el-step title="已发货" :description="order.status >= 2 ? '已发货' : ''" />
            <el-step title="已完成" :description="order.status >= 3 ? '已完成' : ''" />
          </el-steps>
        </div>
      </div>
    </div>

    <!-- 订单信息 -->
    <div class="order-info-section">
      <el-row :gutter="20">
        <!-- 订单基本信息 -->
        <el-col :xs="24" :md="24">
          <el-card>
            <template #header>
              <h3>订单信息</h3>
            </template>
            <el-descriptions :column="1" border>
              <el-descriptions-item label="订单号">{{ order.orderNo || 'N/A' }}</el-descriptions-item>
              <el-descriptions-item label="订单状态">
                <el-tag :type="getStatusType(order.status)">
                  {{ getStatusText(order.status) }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="下单时间">{{ formatDate(order.createdTime) }}</el-descriptions-item>
              <el-descriptions-item label="更新时间">{{ formatDate(order.updatedTime) }}</el-descriptions-item>
              <el-descriptions-item label="订单总额">
                <span class="total-amount-text">¥{{ Number(order.totalAmount)?.toFixed(2) }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="支付方式" v-if="order.paymentMethod">
                {{ getPaymentMethodText(order.paymentMethod) }}
              </el-descriptions-item>
            </el-descriptions>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 商品清单 -->
    <el-card class="products-section">
      <template #header>
        <h3>商品清单</h3>
      </template>
      <div class="products-table">
        <el-table :data="order.items" style="width: 100%">
          <el-table-column label="商品" width="300">
            <template #default="{ row }">
              <div class="product-cell">
                <div class="product-image">
                  <img :src="getProductImage(row)" :alt="row.productName" />
                </div>
                <div class="product-info">
                  <div class="product-name">{{ row.productName }}</div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="单价" width="120">
            <template #default="{ row }">
              ¥{{ Number(row.productPrice)?.toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" width="100" />
          <el-table-column label="小计" width="120">
            <template #default="{ row }">
              ¥{{ (Number(row.productPrice) * row.quantity)?.toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120">
            <template #default="{ row }">
              <el-button type="text" @click="viewProduct(row.productId)">查看商品</el-button>
              <el-button type="text" @click="buyAgain(row)" v-if="order.status === 3">再次购买</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>

    <!-- 金额信息 -->
    <el-card class="amount-section">
      <template #header>
        <h3>金额信息</h3>
      </template>
      <div class="amount-details">
        <div class="amount-row">
          <span>商品总价</span>
          <span>¥{{ Number(order.totalAmount)?.toFixed(2) }}</span>
        </div>
        <div class="amount-row">
          <span>运费</span>
          <span v-if="order.shippingFee > 0">¥{{ Number(order.shippingFee || 0)?.toFixed(2) }}</span>
          <span v-else class="free">免运费</span>
        </div>
        <div class="amount-row">
          <span>优惠</span>
          <span class="discount">-¥{{ Number(order.discount || 0)?.toFixed(2) }}</span>
        </div>
        <div class="amount-row total">
          <span>应付总额</span>
          <span class="total-amount">
            ¥{{ Number(order.totalAmount + (order.shippingFee || 0) - (order.discount || 0))?.toFixed(2) }}
          </span>
        </div>
      </div>
    </el-card>

    <!-- 操作按钮 -->
    <div class="action-section">
      <div class="action-buttons">
        <el-button @click="goBack">返回订单列表</el-button>
        <el-button
            v-if="order.status === 0"
            type="primary"
            @click="payOrder"
        >
          去支付
        </el-button>
        <el-button
            v-if="order.status === 2"
            type="success"
            @click="confirmReceipt"
        >
          确认收货
        </el-button>
        <el-button
            v-if="[0, 1, 2].includes(order.status)"
            type="warning"
            plain
            @click="cancelOrder"
        >
          取消订单
        </el-button>
        <el-button
            v-if="order.status === 3"
            type="primary"
            plain
            @click="applyAfterSales"
        >
          申请售后
        </el-button>
        <el-button
            type="info"
            plain
            @click="printOrder"
        >
          打印订单
        </el-button>
      </div>
    </div>
  </div>

  <!-- 加载状态 -->
  <div class="loading-state" v-else-if="loading">
    <el-skeleton :rows="10" animated />
  </div>

  <!-- 错误状态 -->
  <div class="error-state" v-else>
    <el-empty description="订单不存在或已删除" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { orderApi } from '@/api/order'
import { orderItemApi } from '@/api/orderItem'
import { cartApi } from '@/api/cart'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const order = ref(null)
const loading = ref(true)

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

const getPaymentMethodText = (method) => {
  const methods = {
    'alipay': '支付宝',
    'wechat': '微信支付',
    'balance': '余额支付',
    'card': '银行卡支付'
  }
  return methods[method] || method || '未知支付方式'
}

const getStepActive = (status) => {
  // 根据订单状态决定步骤激活位置
  switch (status) {
    case 0: return 1 // 待支付
    case 1: return 2 // 已支付
    case 2: return 3 // 已发货
    case 3: return 4 // 已完成
    case 4: return 0 // 已取消（不激活任何步骤）
    default: return 1
  }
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
      minute: '2-digit',
      second: '2-digit'
    }).replace(/\//g, '-')
  } catch (error) {
    console.error('日期格式化失败:', error)
    return dateString
  }
}

const getProductImage = (item) => {
  // 假设商品有image字段，如果没有则使用默认图片
  return item.product?.image || 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=60&h=60'
}

const viewProduct = (productId) => {
  router.push(`/user/products/${productId}`)
}

const buyAgain = async (item) => {
  try {
    // 检查用户是否登录
    if (!authStore .user) {
      ElMessage.warning('请先登录')
      router.push('/login')
      return
    }

    const userId = authStore .user.id

    // 将商品加入购物车
    const response = await cartApi.addToCart(userId, item.productId, item.quantity)

    if (response.data?.success) {
      ElMessage.success('商品已加入购物车')
      router.push('/user/cart')
    } else {
      ElMessage.error(response.data?.message || '加入购物车失败')
    }
  } catch (error) {
    console.error('再次购买失败:', error)
    ElMessage.error('再次购买失败: ' + (error.response?.data?.message || error.message))
  }
}

const goBack = () => {
  router.push('/user/orders')
}

const payOrder = async () => {
  try {
    await ElMessageBox.confirm('确认支付订单吗？', '支付确认', {
      type: 'warning'
    })

    const response = await orderApi.updateStatus(order.value.id, 1)
    if (response.data?.success) {
      ElMessage.success('支付成功')
      loadOrderDetail() // 重新加载订单详情
    } else {
      ElMessage.error(response.data?.message || '支付失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('支付失败: ' + (error.response?.data?.message || error.message))
    }
  }
}

const confirmReceipt = async () => {
  try {
    await ElMessageBox.confirm('确认收到商品了吗？', '确认收货', {
      type: 'warning'
    })

    const response = await orderApi.updateStatus(order.value.id, 3)
    if (response.data?.success) {
      ElMessage.success('确认收货成功')
      loadOrderDetail() // 重新加载订单详情
    } else {
      ElMessage.error(response.data?.message || '确认收货失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败: ' + (error.response?.data?.message || error.message))
    }
  }
}

const cancelOrder = async () => {
  try {
    await ElMessageBox.confirm('确定要取消订单吗？', '取消确认', {
      type: 'warning'
    })

    const response = await orderApi.updateStatus(order.value.id, 4)
    if (response.data?.success) {
      ElMessage.success('订单已取消')
      loadOrderDetail() // 重新加载订单详情
    } else {
      ElMessage.error(response.data?.message || '取消失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消失败: ' + (error.response?.data?.message || error.message))
    }
  }
}

const applyAfterSales = () => {
  ElMessage.info('售后功能开发中...')
}

const printOrder = () => {
  window.print()
}

const loadOrderDetail = async () => {
  loading.value = true
  const orderId = parseInt(route.params.id)

  try {
    console.log('正在加载订单详情，订单ID:', orderId)

    // 获取订单详情
    const response = await orderApi.getByIdWithItems(orderId)

    console.log('订单详情响应:', response)

    let orderData = null

    // 处理响应数据
    if (response.data) {
      // 如果响应是数组，取第一个元素
      if (Array.isArray(response.data)) {
        orderData = response.data[0]
      }
      // 如果响应是对象
      else if (typeof response.data === 'object') {
        // 检查是否有包装结构
        if (response.data.id) {
          orderData = response.data
        } else if (response.data.data && response.data.data.id) {
          orderData = response.data.data
        }
      }
    }

    if (orderData) {
      console.log('原始订单数据:', orderData)

      // 映射orderItems到items
      if (orderData.orderItems && !orderData.items) {
        orderData.items = orderData.orderItems
        delete orderData.orderItems
      }

      // 确保items存在
      if (!orderData.items) {
        // 尝试单独获取订单项
        try {
          const itemsResponse = await orderItemApi.getByOrderIdWithProducts(orderData.id)
          if (Array.isArray(itemsResponse.data)) {
            orderData.items = itemsResponse.data
          } else if (itemsResponse.data?.data) {
            orderData.items = itemsResponse.data.data
          }
        } catch (error) {
          console.warn('获取订单项失败:', error)
          orderData.items = []
        }
      }

      // 格式化数据
      orderData = {
        ...orderData,
        id: orderData.id,
        orderNo: orderData.orderNo || '',
        userId: orderData.userId,
        totalAmount: Number(orderData.totalAmount) || 0,
        shippingFee: Number(orderData.shippingFee) || 0,
        discount: Number(orderData.discount) || 0,
        status: Number(orderData.status) || 0,
        createdTime: orderData.createdTime || '',
        updatedTime: orderData.updatedTime || '',
        items: orderData.items || []
      }

      // 格式化订单项
      if (orderData.items && Array.isArray(orderData.items)) {
        orderData.items = orderData.items.map(item => ({
          ...item,
          id: item.id,
          productId: item.productId,
          productName: item.productName || '未知商品',
          productPrice: Number(item.productPrice) || 0,
          quantity: Number(item.quantity) || 1,
          product: item.product || null,
          subtotal: (Number(item.productPrice) * Number(item.quantity)) || 0
        }))
      }

      order.value = orderData
      console.log('格式化后的订单数据:', order.value)
      ElMessage.success('订单详情加载成功')
    } else {
      ElMessage.error('订单不存在')
      order.value = null
    }
  } catch (error) {
    console.error('加载订单详情失败:', error)
    console.error('错误堆栈:', error.stack)
    ElMessage.error('加载订单详情失败: ' + (error.response?.data?.message || error.message))
    order.value = null
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadOrderDetail()
})
</script>

<style scoped lang="scss">
.order-detail-page {
  padding: 20px;

  .breadcrumb {
    margin-bottom: 24px;
  }

  .order-status-section {
    margin-bottom: 24px;

    .status-card {
      background: white;
      padding: 30px;
      border-radius: 8px;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);

      .status-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 30px;

        h2 {
          margin: 0;
          font-size: 24px;
          color: var(--text-primary);
        }
      }
    }
  }

  .order-info-section {
    margin-bottom: 24px;

    .el-card {
      margin-bottom: 20px;

      h3 {
        margin: 0;
        font-size: 16px;
        color: var(--text-primary);
      }

      .total-amount-text {
        font-size: 18px;
        font-weight: bold;
        color: var(--primary-color);
      }
    }
  }

  .products-section {
    margin-bottom: 24px;

    h3 {
      margin: 0;
      font-size: 16px;
      color: var(--text-primary);
    }

    .products-table {
      :deep(.el-table) {
        .product-cell {
          display: flex;
          align-items: center;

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
            .product-name {
              font-size: 14px;
              color: var(--text-primary);
              margin-bottom: 4px;
            }

            .product-spec {
              font-size: 12px;
              color: var(--text-secondary);
            }
          }
        }
      }
    }
  }

  .amount-section {
    margin-bottom: 24px;

    h3 {
      margin: 0;
      font-size: 16px;
      color: var(--text-primary);
    }

    .amount-details {
      .amount-row {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 12px 0;
        border-bottom: 1px dashed var(--border-color-light);

        &:last-child {
          border-bottom: none;
        }

        &.total {
          font-size: 18px;
          font-weight: bold;

          .total-amount {
            font-size: 24px;
            color: var(--primary-color);
          }
        }

        .discount {
          color: var(--success-color);
        }

        .free {
          color: var(--success-color);
        }
      }
    }
  }

  .action-section {
    background: white;
    padding: 20px;
    border-radius: 8px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);

    .action-buttons {
      display: flex;
      justify-content: flex-end;
      gap: 12px;
    }
  }
}

.loading-state,
.error-state {
  padding: 40px;
}

@media (max-width: 768px) {
  .order-detail-page {
    padding: 16px;

    .order-status-section {
      .status-card {
        padding: 20px;

        .status-header {
          flex-direction: column;
          align-items: flex-start;
          gap: 12px;
          margin-bottom: 20px;
        }
      }
    }

    .action-section {
      .action-buttons {
        flex-direction: column;

        .el-button {
          width: 100%;
        }
      }
    }
  }
}
</style>