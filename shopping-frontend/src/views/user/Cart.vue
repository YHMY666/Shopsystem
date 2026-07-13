<template>
  <div class="cart-page">
    <!-- 面包屑导航 -->
    <div class="breadcrumb">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/user/home' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item>购物车</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <!-- 登录提示 -->
    <div class="login-prompt" v-if="!isLoggedIn">
      <el-alert
          title="请先登录"
          description="登录后可以查看和管理购物车"
          type="warning"
          show-icon
          :closable="false"
      />
      <div class="login-actions">
        <el-button type="primary" @click="goToLogin">立即登录</el-button>
        <el-button @click="goToProducts">先逛逛</el-button>
      </div>
    </div>

    <div class="cart-container" v-else-if="cartItems.length > 0">
      <!-- 购物车头部 -->
      <div class="cart-header">
        <div class="header-left">
          <!-- 修改这里：绑定到 allChecked -->
          <el-checkbox v-model="allChecked" @change="handleAllCheck">全选</el-checkbox>
          <span>商品信息</span>
        </div>
        <div class="header-right">
          <span>单价</span>
          <span>数量</span>
          <span>小计</span>
          <span>操作</span>
        </div>
      </div>

      <!-- 购物车列表 -->
      <div class="cart-list">
        <div
            class="cart-item"
            v-for="item in cartItems"
            :key="item.id"
            :class="{ 'item-checked': item.checked }"
        >
          <div class="item-left">
            <!-- 修改这里：绑定到 item.checked -->
            <el-checkbox v-model="item.checked" @change="handleItemCheck(item)" />
            <div class="item-image" @click="goToProductDetail(item.productId)">
              <img :src="getProductImage(item)" :alt="item.productName" />
            </div>
            <div class="item-info">
              <h3 class="item-name" @click="goToProductDetail(item.productId)">
                {{ item.productName || '商品名称' }}
              </h3>
              <p class="item-desc">{{ item.productDescription || '商品描述' }}</p>
            </div>
          </div>
          <div class="item-right">
            <div class="item-price">
              ¥{{ getProductPrice(item)?.toFixed(2) }}
            </div>
            <div class="item-quantity">
              <el-input-number
                  v-model="item.quantity"
                  :min="1"
                  :max="getProductStock(item)"
                  @change="handleQuantityChange(item)"
              />
            </div>
            <div class="item-subtotal">
              ¥{{ (getProductPrice(item) * item.quantity)?.toFixed(2) }}
            </div>
            <div class="item-actions">
              <el-button type="text" @click="removeCartItem(item.id)" style="color: #f56c6c">
                删除
              </el-button>
              <el-button type="text" @click="addToFavorites(item)">
                移入收藏
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 购物车底部 -->
      <div class="cart-footer">
        <div class="footer-left">
          <!-- 修改这里：绑定到 allChecked -->
          <el-checkbox v-model="allChecked" @change="handleAllCheck">全选</el-checkbox>
          <el-button type="text" @click="clearCart">清空购物车</el-button>
          <el-button type="text" @click="batchRemoveSelectedItems" :disabled="selectedCount === 0">
            批量删除
          </el-button>
          <span class="selected-count">已选 {{ selectedCount }} 件商品</span>
        </div>
        <div class="footer-right">
          <div class="total-info">
            <div class="total-amount">
              合计: <span class="amount">¥{{ totalAmount?.toFixed(2) }}</span>
            </div>
            <div class="discount-info">
              已优惠: ¥{{ discountAmount?.toFixed(2) }}
            </div>
          </div>
          <el-button
              type="success"
              size="large"
              :disabled="selectedCount === 0"
              @click="goToCheckout"
          >
            去结算 ({{ selectedCount }})
          </el-button>
        </div>
      </div>

      <!-- 你可能还喜欢 -->
      <div class="recommend-section" v-if="recommendProducts.length > 0">
        <h2 class="section-title">猜你喜欢</h2>
        <div class="recommend-grid">
          <div
              class="product-card"
              v-for="product in recommendProducts"
              :key="product.id"
              @click="goToProductDetail(product.id)"
          >
            <div class="product-image">
              <img :src="getProductMainImage(product)" :alt="product.name" />
            </div>
            <div class="product-info">
              <h3 class="product-name">{{ product.name }}</h3>
              <div class="product-price">¥{{ product.price?.toFixed(2) }}</div>
              <el-button type="primary" size="small" @click.stop="addProductToCart(product)">
                加入购物车
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 空购物车 -->
    <div class="empty-cart" v-else-if="isLoggedIn">
      <div class="empty-content">
        <el-empty description="购物车是空的">
          <template #image>
            <el-icon :size="100"><ShoppingCart /></el-icon>
          </template>
        </el-empty>
        <div class="empty-actions">
          <el-button type="primary" size="large" @click="goToProducts">
            去逛逛
          </el-button>
          <el-button size="large" @click="goToHome">
            返回首页
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ShoppingCart } from '@element-plus/icons-vue'
import { useAuthStore  } from '@/stores/auth'
import { cartApi } from '@/api/cart'
import { productApi } from '@/api/product'

const router = useRouter()
const authStore = useAuthStore()

const cartItems = ref([])
const allChecked = ref(false)
const recommendProducts = ref([])
const discountAmount = ref(0)
const loading = ref(false)

// 计算属性
const isLoggedIn = computed(() => {
  return !!authStore.user
})

const currentUserId = computed(() => {
  return authStore.user?.id
})

// 修改这里：使用 cartItems 中的 checked 属性
const selectedCount = computed(() => {
  return cartItems.value.filter(item => item.checked).length
})

const selectedItems = computed(() => {
  return cartItems.value.filter(item => item.checked)
})

const totalAmount = computed(() => {
  return cartItems.value
      .filter(item => item.checked)
      .reduce((sum, item) => {
        const price = getProductPrice(item)
        return sum + (price * item.quantity)
      }, 0)
})

// 监听商品勾选状态变化
watch(() => cartItems.value.map(item => item.checked), () => {
  allChecked.value = cartItems.value.length > 0 && cartItems.value.every(item => item.checked)
}, { deep: true })

// 方法
const getProductImage = (item) => {
  if (item.product && item.product.images && item.product.images.length > 0) {
    return item.product.images[0]
  }
  if (item.product && item.product.mainImage) {
    return item.product.mainImage
  }
  if (item.product && item.product.image) {
    return item.product.image
  }
  return 'https://picsum.photos/100/100?random=' + item.productId
}

const getProductMainImage = (product) => {
  if (product.images && product.images.length > 0) {
    return product.images[0]
  }
  if (product.mainImage) {
    return product.mainImage
  }
  if (product.image) {
    return product.image
  }
  return 'https://picsum.photos/200/200?random=' + product.id
}

const getProductPrice = (item) => {
  if (item.product && item.product.price !== undefined) {
    return item.product.price
  }
  if (item.price !== undefined) {
    return item.price
  }
  return 0
}

const getProductStock = (item) => {
  if (item.product && item.product.stock !== undefined) {
    return item.product.stock
  }
  if (item.stock !== undefined) {
    return item.stock
  }
  return 99
}

const goToProductDetail = (productId) => {
  router.push(`/user/products/${productId}`)
}

// 修改这里：使用 selectedItems 计算属性
const goToCheckout = () => {
  if (selectedItems.value.length === 0) {
    ElMessage.warning('请选择要结算的商品')
    return
  }

  // 获取选中的购物车项ID
  const selectedIds = selectedItems.value.map(item => item.id)

  // 跳转到结算页面，传递选中的商品ID
  router.push({
    path: '/user/checkout',
    query: {
      selectedIds: JSON.stringify(selectedIds)
    }
  })
}

const goToProducts = () => {
  router.push('/user/products')
}

const goToHome = () => {
  router.push('/user/home')
}

const goToLogin = () => {
  router.push('/login')
}

const handleAllCheck = (checked) => {
  cartItems.value.forEach(item => {
    item.checked = checked
  })
}

// 添加这个函数来处理单个商品的勾选
const handleItemCheck = (item) => {
  // 不需要做任何事，因为v-model已经双向绑定了
  console.log('商品勾选状态变化:', item.id, item.checked)
}

const handleQuantityChange = async (item) => {
  try {
    await cartApi.updateQuantity(item.id, item.quantity)
    item.subtotal = getProductPrice(item) * item.quantity
    await updateCartStatistics()
    ElMessage.success('数量更新成功')
  } catch (error) {
    ElMessage.error('更新数量失败: ' + (error.message || '网络错误'))
    await loadCartData()
  }
}

const removeCartItem = async (itemId) => {
  try {
    await ElMessageBox.confirm('确定要删除这个商品吗？', '提示', {
      type: 'warning'
    })

    await cartApi.removeCartItem(itemId)
    ElMessage.success('删除成功')
    await loadCartData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败: ' + (error.message || '网络错误'))
    }
  }
}

const addToFavorites = (item) => {
  ElMessage.success('已移入收藏夹')
}

const clearCart = async () => {
  try {
    await ElMessageBox.confirm('确定要清空购物车吗？', '提示', {
      type: 'warning'
    })

    await cartApi.clearCart(currentUserId.value)
    cartItems.value = []
    ElMessage.success('购物车已清空')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('清空失败: ' + (error.message || '网络错误'))
    }
  }
}

const addProductToCart = async (product) => {
  try {
    await cartApi.addToCart(currentUserId.value, product.id, 1)
    ElMessage.success('已加入购物车')
    await loadCartData()
  } catch (error) {
    ElMessage.error('加入购物车失败: ' + (error.message || '网络错误'))
  }
}

const updateCartStatistics = async () => {
  try {
    const totalAmountRes = await cartApi.getCartTotalAmount(currentUserId.value)
    if (totalAmountRes.data !== undefined) {
      // 这里可以根据需要更新折扣金额
    }
  } catch (error) {
    console.error('获取购物车统计信息失败:', error)
  }
}

// 修改这里：确保加载时添加 checked 属性
const loadCartData = async () => {
  loading.value = true
  try {
    if (!currentUserId.value) {
      console.log('用户ID为空，无法加载购物车')
      cartItems.value = []
      return
    }

    console.log('加载购物车，用户ID:', currentUserId.value)

    const response = await cartApi.getCartWithProducts(currentUserId.value)
    console.log('购物车API响应:', response)

    let cartItemsData = response.data
    console.log('购物车数据:', cartItemsData)

    if (cartItemsData && Array.isArray(cartItemsData)) {
      cartItems.value = cartItemsData.map(item => ({
        id: Number(item.id) || 0,
        productId: Number(item.productId) || 0,
        quantity: Number(item.quantity) || 1,
        productName: item.product?.name || '商品名称',
        productDescription: item.product?.description || '商品描述',
        price: Number(item.product?.price) || 0,
        stock: Number(item.product?.stock) || 0,
        checked: false, // 确保每个商品都有 checked 属性
        product: item.product || null
      }))
    } else {
      cartItems.value = []
    }

    console.log('最终购物车数据:', cartItems.value)

  } catch (error) {
    console.error('加载购物车数据失败:', error)
    console.error('错误详情:', error.response?.data || error.message)
    ElMessage.error('加载购物车失败: ' + (error.message || '网络错误'))
    cartItems.value = []
  } finally {
    loading.value = false
  }
}

const loadRecommendProducts = async () => {
  try {
    const response = await productApi.getAvailableProducts()

    if (response.data && Array.isArray(response.data)) {
      recommendProducts.value = response.data.slice(0, 4)
    } else if (response.data && response.data.records) {
      recommendProducts.value = response.data.records.slice(0, 4)
    } else if (response.data && response.data.data) {
      const data = response.data.data
      if (Array.isArray(data)) {
        recommendProducts.value = data.slice(0, 4)
      }
    } else {
      const allResponse = await productApi.getAll()
      if (allResponse.data && Array.isArray(allResponse.data)) {
        recommendProducts.value = allResponse.data.slice(0, 4)
      }
    }
  } catch (error) {
    console.error('加载推荐商品失败:', error)
    try {
      const pageResponse = await productApi.getByPage(1, 4)
      if (pageResponse.data && pageResponse.data.records) {
        recommendProducts.value = pageResponse.data.records
      }
    } catch (pageError) {
      console.error('分页查询商品失败:', pageError)
      recommendProducts.value = []
    }
  }
}

// 修改这里：使用 cartItems 中的 checked 属性
const batchRemoveSelectedItems = async () => {
  const selectedIds = cartItems.value
      .filter(item => item.checked)
      .map(item => item.id)

  if (selectedIds.length === 0) {
    ElMessage.warning('请选择要删除的商品')
    return
  }

  try {
    await ElMessageBox.confirm(`确定要删除选中的${selectedIds.length}件商品吗？`, '提示', {
      type: 'warning'
    })

    await cartApi.batchRemoveCartItems(selectedIds)
    ElMessage.success('删除成功')
    await loadCartData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败: ' + (error.message || '网络错误'))
    }
  }
}

onMounted(() => {
  if (isLoggedIn.value) {
    loadCartData()
    loadRecommendProducts()
  }
})

watch(isLoggedIn, (newVal) => {
  if (newVal) {
    loadCartData()
    loadRecommendProducts()
  } else {
    cartItems.value = []
    recommendProducts.value = []
  }
})

watch(currentUserId, (newVal) => {
  if (newVal) {
    loadCartData()
  }
})
</script>

<style scoped lang="scss">
.cart-page {
  padding: 20px;

  .breadcrumb {
    margin-bottom: 24px;
  }

  .login-prompt {
    background: white;
    border-radius: 8px;
    padding: 20px;
    margin-bottom: 20px;

    .login-actions {
      margin-top: 20px;
      display: flex;
      gap: 16px;
    }
  }

  .cart-container {
    .cart-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 16px 20px;
      background: white;
      border-radius: 8px 8px 0 0;
      border-bottom: 1px solid var(--border-color);

      .header-left {
        display: flex;
        align-items: center;
        gap: 20px;

        span {
          font-weight: bold;
          color: var(--text-primary);
        }
      }

      .header-right {
        display: flex;
        align-items: center;
        gap: 60px;

        span {
          width: 80px;
          text-align: center;
          font-weight: bold;
          color: var(--text-primary);
        }
      }
    }

    .cart-list {
      background: white;

      .cart-item {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 20px;
        border-bottom: 1px solid var(--border-color-light);
        transition: all 0.3s;

        &.item-checked {
          background-color: #f5f7fa;
        }

        &:hover {
          background-color: #fafafa;
        }

        .item-left {
          display: flex;
          align-items: center;
          gap: 20px;
          flex: 1;

          .item-image {
            width: 100px;
            height: 100px;
            border-radius: 4px;
            overflow: hidden;
            cursor: pointer;

            img {
              width: 100%;
              height: 100%;
              object-fit: cover;
            }
          }

          .item-info {
            flex: 1;

            .item-name {
              margin: 0 0 8px;
              font-size: 16px;
              color: var(--text-primary);
              cursor: pointer;

              &:hover {
                color: var(--primary-color);
              }
            }

            .item-desc {
              margin: 0;
              font-size: 14px;
              color: var(--text-secondary);
              line-height: 1.4;
              max-height: 40px;
              overflow: hidden;
              display: -webkit-box;
              -webkit-line-clamp: 2;
              -webkit-box-orient: vertical;
            }
          }
        }

        .item-right {
          display: flex;
          align-items: center;
          gap: 60px;

          & > div {
            width: 80px;
            text-align: center;
          }

          .item-price {
            font-size: 16px;
            color: var(--text-primary);
            font-weight: bold;
          }

          .item-subtotal {
            font-size: 18px;
            color: var(--primary-color);
            font-weight: bold;
          }

          .item-actions {
            display: flex;
            flex-direction: column;
            gap: 8px;

            .el-button {
              padding: 4px 0;
            }
          }
        }
      }
    }

    .cart-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 20px;
      background: white;
      border-radius: 0 0 8px 8px;
      margin-top: 2px;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);

      .footer-left {
        display: flex;
        align-items: center;
        gap: 20px;

        .selected-count {
          color: var(--text-secondary);
          font-size: 14px;
        }
      }

      .footer-right {
        display: flex;
        align-items: center;
        gap: 40px;

        .total-info {
          text-align: right;

          .total-amount {
            font-size: 18px;
            color: var(--text-primary);

            .amount {
              font-size: 24px;
              color: var(--primary-color);
              font-weight: bold;
            }
          }

          .discount-info {
            font-size: 14px;
            color: var(--text-secondary);
            margin-top: 4px;
          }
        }

        .el-button {
          min-width: 160px;
          height: 48px;
          font-size: 16px;
        }
      }
    }

    .recommend-section {
      margin-top: 40px;

      .section-title {
        margin: 0 0 24px;
        font-size: 20px;
        color: var(--text-primary);
      }

      .recommend-grid {
        display: grid;
        grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
        gap: 24px;

        .product-card {
          background: white;
          border-radius: 8px;
          overflow: hidden;
          box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
          transition: all 0.3s;
          cursor: pointer;

          &:hover {
            transform: translateY(-4px);
            box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
          }

          .product-image {
            height: 150px;

            img {
              width: 100%;
              height: 100%;
              object-fit: cover;
            }
          }

          .product-info {
            padding: 16px;

            .product-name {
              margin: 0 0 8px;
              font-size: 14px;
              color: var(--text-primary);
              white-space: nowrap;
              overflow: hidden;
              text-overflow: ellipsis;
            }

            .product-price {
              font-size: 18px;
              font-weight: bold;
              color: var(--primary-color);
              margin-bottom: 12px;
            }

            .el-button {
              width: 100%;
            }
          }
        }
      }
    }
  }

  .empty-cart {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    min-height: 400px;
    background: white;
    border-radius: 8px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);

    .empty-content {
      text-align: center;

      .empty-actions {
        margin-top: 30px;
        display: flex;
        gap: 20px;
      }
    }
  }
}

@media (max-width: 768px) {
  .cart-page {
    padding: 16px;

    .cart-container {
      .cart-header {
        display: none;
      }

      .cart-item {
        flex-direction: column;
        align-items: stretch;
        gap: 16px;

        .item-left {
          .item-info {
            .item-desc {
              -webkit-line-clamp: 1;
            }
          }
        }

        .item-right {
          justify-content: space-between;
          gap: 0;

          & > div {
            width: auto;
          }

          .item-quantity {
            order: -1;
          }

          .item-actions {
            flex-direction: row;
            gap: 16px;
          }
        }
      }

      .cart-footer {
        flex-direction: column;
        gap: 20px;

        .footer-right {
          flex-direction: column;
          gap: 20px;
          width: 100%;

          .total-info {
            text-align: center;
            width: 100%;
          }

          .el-button {
            width: 100%;
          }
        }
      }

      .recommend-section {
        .recommend-grid {
          grid-template-columns: repeat(2, 1fr);
          gap: 16px;
        }
      }
    }
  }
}
</style>