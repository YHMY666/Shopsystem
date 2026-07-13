<template>
  <div class="checkout-page">
    <!-- 面包屑导航 -->
    <div class="breadcrumb">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/user/home' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item :to="{ path: '/user/cart' }">购物车</el-breadcrumb-item>
        <el-breadcrumb-item>结算订单</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-state">
      <el-skeleton :rows="6" animated />
    </div>

    <!-- 内容 -->
    <div v-else class="checkout-container">
      <!-- 商品清单 -->
      <el-card class="products-section">
        <template #header>
          <h3>商品清单</h3>
          <el-button v-if="checkoutItems.length > 0" type="text" @click="goBackToCart">
            修改购物车
          </el-button>
        </template>
        <div class="products-list" v-if="checkoutItems.length > 0">
          <div class="product-item" v-for="item in checkoutItems" :key="item.id">
            <div class="product-image">
              <img :src="getProductImage(item)" :alt="item.product?.name || '商品'" />
            </div>
            <div class="product-info">
              <h4 class="product-name">{{ item.product?.name || '商品' }}</h4>
              <p class="product-desc">{{ item.product?.description || '' }}</p>
            </div>
            <div class="product-price">¥{{ getProductPrice(item)?.toFixed(2) }}</div>
            <div class="product-quantity">×{{ item.quantity }}</div>
            <div class="product-subtotal">¥{{ (getProductPrice(item) * item.quantity)?.toFixed(2) }}</div>
          </div>
        </div>
        <div v-else class="empty-cart">
          <el-empty description="购物车为空" />
          <div class="empty-actions">
            <el-button type="primary" @click="goBackToCart">返回购物车</el-button>
            <el-button type="info" @click="router.push('/user/products')">去逛逛</el-button>
          </div>
        </div>
      </el-card>

      <!-- 支付方式 -->
      <el-card class="payment-section">
        <template #header>
          <h3>支付方式</h3>
        </template>
        <div class="payment-options">
          <div
              class="payment-option"
              v-for="option in paymentOptions"
              :key="option.value"
              :class="{ selected: paymentMethod === option.value }"
              @click="paymentMethod = option.value"
          >
            <div class="option-icon">
              <el-icon :size="24"><component :is="option.icon" /></el-icon>
            </div>
            <div class="option-info">
              <h4>{{ option.name }}</h4>
              <p>{{ option.description }}</p>
            </div>
          </div>
        </div>
      </el-card>

      <!-- 订单备注 -->
      <el-card class="remark-section">
        <template #header>
          <h3>订单备注</h3>
        </template>
        <el-input
            v-model="orderRemark"
            type="textarea"
            :rows="3"
            placeholder="请输入订单备注（选填）"
            maxlength="200"
            show-word-limit
        />
      </el-card>

      <!-- 订单金额 -->
      <el-card class="amount-section">
        <template #header>
          <h3>订单金额</h3>
        </template>
        <div class="amount-details">
          <div class="amount-row">
            <span>商品总价</span>
            <span>¥{{ totalAmount?.toFixed(2) }}</span>
          </div>
          <div class="amount-row">
            <span>运费</span>
            <span v-if="shippingFee > 0">¥{{ shippingFee?.toFixed(2) }}</span>
            <span v-else class="free">免运费</span>
          </div>
          <div class="amount-row">
            <span>优惠</span>
            <span class="discount">-¥{{ discount?.toFixed(2) }}</span>
          </div>
          <div class="amount-row total">
            <span>应付总额</span>
            <span class="total-amount">¥{{ finalAmount?.toFixed(2) }}</span>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 底部结算栏 -->
    <div class="checkout-footer" v-if="!loading && checkoutItems.length > 0">
      <div class="footer-left">
        <span class="total-label">应付总额：</span>
        <span class="total-price">¥{{ finalAmount?.toFixed(2) }}</span>
      </div>
      <div class="footer-right">
        <el-button type="warning" size="large" @click="goBackToCart">
          返回购物车
        </el-button>
        <el-button
            type="success"
            size="large"
            :loading="submitting"
            @click="submitOrder"
            :disabled="checkoutItems.length === 0"
        >
          提交订单
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Money, Wallet, CreditCard } from '@element-plus/icons-vue'
import { cartApi } from '@/api/cart'
import { orderApi } from '@/api/order'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

// 数据
const checkoutItems = ref([])
const paymentMethod = ref('alipay')
const orderRemark = ref('')
const shippingFee = ref(0)
const discount = ref(0)
const submitting = ref(false)
const loading = ref(false)

// 支付选项
const paymentOptions = [
  { value: 'alipay', name: '支付宝', icon: CreditCard, description: '推荐使用支付宝支付' },
  { value: 'wechat', name: '微信支付', icon: Wallet, description: '推荐使用微信支付' },
  { value: 'balance', name: '余额支付', icon: Money, description: '使用账户余额支付' },
  { value: 'card', name: '银行卡支付', icon: CreditCard, description: '支持各大银行' }
]

// 计算属性
const totalAmount = computed(() => {
  return checkoutItems.value.reduce((sum, item) => {
    const price = getProductPrice(item)
    return sum + (price * item.quantity)
  }, 0)
})

const finalAmount = computed(() => {
  return totalAmount.value + shippingFee.value - discount.value
})

// 方法
const getProductImage = (item) => {
  // 使用真实商品图片，如果没有则使用默认图片
  if (item.product && item.product.image) {
    return item.product.image
  }
  // 如果没有图片，根据商品ID生成随机图片
  return `https://picsum.photos/80/80?random=${item.productId || item.id}`
}

const getProductPrice = (item) => {
  // 优先使用商品对象的price，其次使用item的price
  return item.product?.price || item.price || 0
}

const goBackToCart = () => {
  router.push('/user/cart')
}

const submitOrder = async () => {
  if (checkoutItems.value.length === 0) {
    ElMessage.warning('购物车为空，无法提交订单')
    return
  }

  try {
    // 确认订单
    await ElMessageBox.confirm(
        `确认提交订单吗？\n总金额：¥${finalAmount.value.toFixed(2)}`,
        '确认订单',
        {
          confirmButtonText: '确认提交',
          cancelButtonText: '再想想',
          type: 'warning'
        }
    )

    submitting.value = true

    // 生成订单号
    const generateOrderNo = () => {
      const date = new Date()
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      const hours = String(date.getHours()).padStart(2, '0')
      const minutes = String(date.getMinutes()).padStart(2, '0')
      const seconds = String(date.getSeconds()).padStart(2, '0')
      const random = Math.floor(Math.random() * 1000).toString().padStart(3, '0')
      return `ORDER${year}${month}${day}${hours}${minutes}${seconds}${random}`
    }

    // 构建订单数据 - 只包含数据库表中存在的字段
    const orderData = {
      orderNo: generateOrderNo(), // 订单号（必需）
      userId: authStore.user.id,  // 用户ID（必需）
      totalAmount: finalAmount.value, // 总金额（必需）
      status: 0, // 待支付状态（必需）
      // 注意：数据库表中没有以下字段，所以不提交
      // paymentMethod: paymentMethod.value,
      // remark: orderRemark.value,
      // shippingFee: shippingFee.value,
      // discount: discount.value,
      orderItems: checkoutItems.value.map(item => ({
        productId: item.productId,
        productName: item.product?.name || '商品',
        productPrice: getProductPrice(item), // 不要用toFixed(2)，保持Number类型
        quantity: item.quantity
      }))
    }

    console.log('提交订单数据:', JSON.stringify(orderData, null, 2))
    console.log('数据类型检查:')
    console.log('totalAmount类型:', typeof orderData.totalAmount)
    console.log('productPrice类型:', typeof orderData.orderItems[0]?.productPrice)

    // 调用真实API创建订单
    const response = await orderApi.create(orderData)

    console.log('创建订单响应:', response)

    let orderId = null

    // 处理响应数据
    if (response.data) {
      console.log('响应数据结构:', response.data)

      // 根据您的API响应结构调整
      if (response.data.orderId) {
        orderId = response.data.orderId
      } else if (response.data.id) {
        orderId = response.data.id
      } else if (response.data.data && response.data.data.orderId) {
        orderId = response.data.data.orderId
      } else if (response.data.data && response.data.data.id) {
        orderId = response.data.data.id
      } else if (response.data) {
        // 如果响应直接是订单对象
        const order = response.data
        orderId = order.id || order.orderId
      }
    }

    if (orderId) {
      ElMessage.success(`订单提交成功！订单号：${orderData.orderNo}`)

      // 清空购物车中的相关商品
      try {
        const userId = authStore.user.id
        for (const item of checkoutItems.value) {
          try {
            await cartApi.removeCartItemByProduct(userId, item.productId)
          } catch (cartError) {
            console.warn(`移除购物车商品失败: ${item.productId}`, cartError)
          }
        }
        console.log('已尝试清空购物车中的商品')
      } catch (error) {
        console.warn('清空购物车失败:', error)
      }

      // 跳转到订单详情页
      router.push(`/user/orders/${orderId}`)
    } else {
      ElMessage.error('订单创建失败：未获取到订单ID')
      console.log('完整响应数据用于调试:', response.data)
      submitting.value = false
    }

  } catch (error) {
    if (error !== 'cancel') {
      console.error('提交订单失败:', error)

      if (error.response) {
        console.error('错误状态码:', error.response.status)
        console.error('错误响应数据:', error.response.data)
        console.error('错误响应头:', error.response.headers)

        let errorMessage = '提交订单失败'
        if (error.response.data) {
          if (typeof error.response.data === 'string') {
            errorMessage = error.response.data
          } else if (error.response.data.message) {
            errorMessage = error.response.data.message
          } else if (error.response.data.error) {
            errorMessage = error.response.data.error
          }
        }
        ElMessage.error(errorMessage)
      } else if (error.request) {
        console.error('没有收到响应:', error.request)
        ElMessage.error('服务器未响应，请检查网络连接')
      } else {
        console.error('请求配置错误:', error.message)
        ElMessage.error('请求配置错误: ' + error.message)
      }
    }
    submitting.value = false
  }
}

const loadCheckoutData = async () => {
  loading.value = true

  try {
    // 检查用户是否登录
    if (!authStore.user) {
      ElMessage.warning('请先登录')
      router.push('/login')
      return
    }

    const userId = authStore.user.id
    console.log('加载结算数据，用户ID:', userId)

    // 从路由参数获取选中的购物车项ID（如果有）
    const selectedCartItemIds = route.query.selectedIds
        ? JSON.parse(route.query.selectedIds)
        : []
    console.log('选中的购物车项ID:', selectedCartItemIds)

    // 获取购物车数据（包含商品信息）
    const response = await cartApi.getCartWithProducts(userId)

    console.log('购物车API响应:', response)

    let cartItems = []

    // 处理响应数据
    if (Array.isArray(response.data)) {
      cartItems = response.data
    } else if (response.data?.data && Array.isArray(response.data.data)) {
      cartItems = response.data.data
    } else if (response.data?.success && Array.isArray(response.data.data)) {
      cartItems = response.data.data
    }

    console.log('购物车原始数据:', cartItems)

    // 如果有选中的购物车项ID，只显示选中的商品
    if (selectedCartItemIds.length > 0) {
      cartItems = cartItems.filter(item => selectedCartItemIds.includes(item.id))
    }

    // 映射购物车数据到结算项
    checkoutItems.value = cartItems.map(item => ({
      id: item.id,
      productId: item.productId,
      quantity: item.quantity || 1,
      product: item.product || null,
      price: item.product?.price || 0
    }))

    console.log('结算项数据:', checkoutItems.value)

    // 计算运费和折扣（根据实际业务逻辑）
    // 这里使用简单规则：满99免运费，满1999减50
    shippingFee.value = totalAmount.value > 99 ? 0 : 15
    discount.value = totalAmount.value > 1999 ? 50 : 0

    if (checkoutItems.value.length === 0) {
      ElMessage.warning('购物车为空，无法结算')
    } else {
      ElMessage.success(`已加载 ${checkoutItems.value.length} 件商品`)
    }

  } catch (error) {
    console.error('加载结算数据失败:', error)
    console.error('错误详情:', error.response?.data || error.message)
    ElMessage.error('加载购物车数据失败: ' + (error.response?.data?.message || error.message))
    checkoutItems.value = []
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadCheckoutData()
})
</script>

<style scoped lang="scss">
.checkout-page {
  padding: 20px;
  padding-bottom: 100px; // 为底部结算栏留出空间

  .breadcrumb {
    margin-bottom: 24px;
  }

  .loading-state {
    padding: 40px 0;
  }

  .checkout-container {
    max-width: 1200px;
    margin: 0 auto;

    .el-card {
      margin-bottom: 20px;

      &:last-child {
        margin-bottom: 0;
      }

      .section-header {
        display: flex;
        justify-content: space-between;
        align-items: center;

        h3 {
          margin: 0;
          font-size: 16px;
          color: var(--text-primary);
        }
      }
    }

    .products-section {
      .products-list {
        .product-item {
          display: flex;
          align-items: center;
          padding: 16px 0;
          border-bottom: 1px solid var(--border-color-light);

          &:last-child {
            border-bottom: none;
          }

          .product-image {
            width: 80px;
            height: 80px;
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
              margin: 0 0 8px;
              font-size: 14px;
              color: var(--text-primary);
              line-height: 1.4;
            }

            .product-desc {
              margin: 0;
              font-size: 12px;
              color: var(--text-secondary);
              line-height: 1.4;
              max-height: 2.8em;
              overflow: hidden;
              text-overflow: ellipsis;
              display: -webkit-box;
              -webkit-line-clamp: 2;
              -webkit-box-orient: vertical;
            }
          }

          .product-price,
          .product-quantity,
          .product-subtotal {
            width: 100px;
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

      .empty-cart {
        text-align: center;
        padding: 40px 0;

        .empty-actions {
          margin-top: 20px;
          display: flex;
          justify-content: center;
          gap: 12px;
        }
      }
    }

    .payment-section {
      .payment-options {
        .payment-option {
          display: flex;
          align-items: center;
          padding: 16px;
          border: 1px solid var(--border-color);
          border-radius: 4px;
          margin-bottom: 12px;
          cursor: pointer;
          transition: all 0.3s;

          &.selected {
            border-color: var(--primary-color);
            background-color: #ecf5ff;
          }

          &:hover {
            border-color: var(--primary-color);
          }

          &:last-child {
            margin-bottom: 0;
          }

          .option-icon {
            margin-right: 16px;
            color: var(--primary-color);
          }

          .option-info {
            flex: 1;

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

    .amount-section {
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
  }

  .checkout-footer {
    position: fixed;
    bottom: 0;
    left: 0;
    right: 0;
    height: 80px;
    background: white;
    border-top: 1px solid var(--border-color);
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 0 40px;
    box-shadow: 0 -2px 12px rgba(0, 0, 0, 0.1);
    z-index: 1000;

    .footer-left {
      .total-label {
        font-size: 16px;
        color: var(--text-secondary);
      }

      .total-price {
        font-size: 24px;
        font-weight: bold;
        color: var(--primary-color);
      }
    }

    .footer-right {
      display: flex;
      gap: 16px;

      .el-button {
        min-width: 120px;
        height: 48px;
        font-size: 16px;
      }
    }
  }
}

@media (max-width: 768px) {
  .checkout-page {
    padding: 16px;
    padding-bottom: 120px;

    .checkout-container {
      .products-section {
        .products-list {
          .product-item {
            flex-wrap: wrap;

            .product-image {
              width: 60px;
              height: 60px;
              margin-right: 12px;
            }

            .product-info {
              flex: 1;
              min-width: 150px;
            }

            .product-price,
            .product-quantity,
            .product-subtotal {
              width: 100%;
              text-align: left;
              margin-bottom: 4px;

              &::before {
                content: attr(data-label);
                color: var(--text-secondary);
                margin-right: 8px;
                font-size: 12px;
              }
            }

            .product-price::before {
              content: '单价：';
            }

            .product-quantity::before {
              content: '数量：';
            }

            .product-subtotal::before {
              content: '小计：';
            }
          }
        }
      }
    }

    .checkout-footer {
      padding: 0 16px;
      height: 100px;
      flex-direction: column;
      justify-content: center;
      gap: 12px;

      .footer-left {
        text-align: center;
      }

      .footer-right {
        width: 100%;

        .el-button {
          flex: 1;
          min-width: auto;
        }
      }
    }
  }
}
</style>