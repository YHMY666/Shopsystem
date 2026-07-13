<template>
  <div class="product-detail" v-if="product">
    <!-- 面包屑导航 -->
    <div class="breadcrumb">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/user/home' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item :to="{ path: '/user/products' }">商品浏览</el-breadcrumb-item>
        <el-breadcrumb-item>{{ product.name }}</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <div class="detail-container">
      <!-- 商品图片（简化版） -->
      <div class="product-images">
        <div class="main-image">
          <el-image
              :src="getProductImage(product)"
              :alt="product.name"
              :preview-src-list="[getProductImage(product)]"
              fit="contain"
              class="image-preview"
          >
            <template #error>
              <div class="image-error">
                <el-icon><Picture /></el-icon>
                <span>图片加载失败</span>
              </div>
            </template>
          </el-image>
        </div>
        <div class="image-tip" v-if="!product.image">
          此商品暂无图片
        </div>
      </div>

      <!-- 商品信息 -->
      <div class="product-info">
        <h1 class="product-name">{{ product.name }}</h1>

        <!-- 商品状态提示 -->
        <div v-if="product.status !== 1" class="status-warning">
          <el-alert
              title="该商品已下架"
              type="warning"
              show-icon
              :closable="false"
          />
        </div>

        <div class="product-meta">
          <div class="product-price">
            <span class="current-price">¥{{ Number(product.price)?.toFixed(2) }}</span>
          </div>
          <div class="product-stock" :class="{ 'low-stock': product.stock <= 10 }">
            库存: {{ product.stock > 0 ? `${product.stock}件` : '缺货' }}
          </div>
        </div>

        <!-- 商品描述 -->
        <div class="product-description">
          <h3>商品描述</h3>
          <p>{{ product.description || '暂无商品描述' }}</p>
        </div>

        <!-- 购买数量 -->
        <div class="quantity-selector">
          <h3>购买数量</h3>
          <div class="quantity-control">
            <el-button @click="decreaseQuantity" :disabled="quantity <= 1">-</el-button>
            <el-input-number
                v-model="quantity"
                :min="1"
                :max="Math.min(product.stock, 999)"
                :disabled="product.stock <= 0 || product.status !== 1"
            />
            <el-button @click="increaseQuantity" :disabled="quantity >= Math.min(product.stock, 999)">+</el-button>
          </div>
          <div class="stock-tips" v-if="product.stock <= 10 && product.stock > 0">
            仅剩{{ product.stock }}件，赶快下单吧！
          </div>
          <div class="stock-tips error" v-if="product.stock <= 0">
            该商品已售罄
          </div>
        </div>

        <!-- 操作按钮 -->
        <div class="action-buttons">
          <el-button
              type="primary"
              size="large"
              @click="addToCart"
              :disabled="product.stock <= 0 || product.status !== 1"
              :loading="cartLoading"
          >
            <el-icon><ShoppingCart /></el-icon>
            加入购物车
          </el-button>
          <el-button
              type="success"
              size="large"
              @click="buyNow"
              :disabled="product.stock <= 0 || product.status !== 1"
              :loading="buyLoading"
          >
            立即购买
          </el-button>
        </div>

        <!-- 商品服务 -->
        <div class="product-services">
          <div class="service-item">
            <el-icon><CircleCheck /></el-icon>
            <span>正品保证</span>
          </div>
          <div class="service-item">
            <el-icon><CircleCheck /></el-icon>
            <span>快速发货</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 商品详情 -->
    <div class="product-detail-content">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="商品详情" name="detail">
          <div class="detail-content">
            <div v-if="product.description" class="description-section">
              <h3>商品介绍</h3>
              <p>{{ product.description }}</p>
            </div>
            <div v-else class="no-detail">
              <el-empty description="暂无商品详情" :image-size="80" />
            </div>
          </div>
        </el-tab-pane>
        <el-tab-pane label="相关推荐" name="recommend">
          <div class="recommend-content">
            <div v-if="recommendProducts.length > 0" class="products-grid">
              <div
                  class="product-card"
                  v-for="item in recommendProducts"
                  :key="item.id"
                  @click="goToProductDetail(item.id)"
              >
                <div class="product-image">
                  <el-image
                      :src="getProductImage(item)"
                      :alt="item.name"
                      fit="cover"
                  >
                    <template #error>
                      <div class="image-error-small">
                        <el-icon><Picture /></el-icon>
                      </div>
                    </template>
                  </el-image>
                </div>
                <div class="product-info">
                  <h3 class="product-name">{{ item.name }}</h3>
                  <div class="product-price">¥{{ Number(item.price)?.toFixed(2) }}</div>
                </div>
              </div>
            </div>
            <div v-else class="no-recommend">
              <el-empty description="暂无推荐商品" :image-size="80" />
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>

  <!-- 加载状态 -->
  <div class="loading-state" v-else-if="loading">
    <el-skeleton :rows="8" animated />
  </div>

  <!-- 错误状态 -->
  <div class="error-state" v-else>
    <el-empty description="商品不存在或已下架" />
    <div class="error-actions">
      <el-button type="primary" @click="goToProducts">返回商品列表</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ShoppingCart,
  CircleCheck,
  Picture
} from '@element-plus/icons-vue'
import { productApi } from '@/api/product'
import { cartApi } from '@/api/cart'
import { useAuthStore  } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const product = ref(null)
const loading = ref(true)
const cartLoading = ref(false)
const buyLoading = ref(false)
const quantity = ref(1)
const activeTab = ref('detail')

// 推荐商品
const recommendProducts = ref([])

// 默认商品图片
const getDefaultImage = (item) => {
  return `https://picsum.photos/400/300?random=${item.id || 0}`
}

// 获取商品图片
const getProductImage = (item) => {
  // 如果商品有图片字段，直接使用
  if (item.image) {
    return item.image
  }
  // 如果没有图片，根据商品ID生成随机图片
  return `https://picsum.photos/400/300?random=${item.id || 0}`
}

const getProductMainImage = (product) => {
  // 同上
  if (product.image) {
    return product.image
  }
  return `https://picsum.photos/400/300?random=${product.id || 0}`
}
// 加载商品详情
const loadProduct = async () => {
  loading.value = true
  const productId = parseInt(route.params.id)

  try {
    console.log('加载商品详情，商品ID:', productId)

    // 获取商品详情
    const response = await productApi.getById(productId)
    console.log('商品详情响应:', response)

    if (response.data) {
      // 根据测试，API直接返回商品对象
      const productData = response.data

      if (productData && productData.id) {
        // 格式化商品数据
        product.value = {
          id: Number(productData.id) || 0,
          name: productData.name || '未命名商品',
          price: Number(productData.price) || 0,
          stock: Number(productData.stock) || 0,
          status: Number(productData.status) || 0,
          description: productData.description || '暂无描述',
          image: productData.image || null
        }

        console.log('商品详情数据:', product.value)
        ElMessage.success('商品详情加载成功')

        // 加载推荐商品
        loadRecommendProducts()
      } else {
        throw new Error('商品不存在')
      }
    } else {
      throw new Error('商品不存在')
    }
  } catch (error) {
    console.error('加载商品详情失败:', error)
    ElMessage.error('加载商品详情失败: ' + (error.response?.data?.message || error.message))
    product.value = null
  } finally {
    loading.value = false
  }
}

// 修改加载推荐商品的逻辑
const loadRecommendProducts = async () => {
  try {
    console.log('开始加载推荐商品...')

    // 根据测试，getAll和getAvailableProducts都直接返回数组
    const response = await productApi.getAll()
    console.log('推荐商品响应:', response)

    if (Array.isArray(response.data)) {
      const allProducts = response.data

      // 过滤掉当前商品，并随机取4个作为推荐
      const filteredProducts = allProducts
          .filter(p => p.id !== product.value?.id)
          .map(p => ({
            ...p,
            id: Number(p.id),
            price: Number(p.price) || 0,
            stock: Number(p.stock) || 0,
            status: Number(p.status) || 0,
            image: p.image || null
          }))

      // 随机选择4个（如果不够则全部显示）
      recommendProducts.value = filteredProducts.length > 4
          ? getRandomItems(filteredProducts, 4)
          : filteredProducts

      console.log('推荐商品:', recommendProducts.value)
    } else {
      recommendProducts.value = []
    }
  } catch (error) {
    console.error('加载推荐商品失败:', error)
    recommendProducts.value = []
  }
}

// 辅助函数：随机选择数组中的元素
const getRandomItems = (array, count) => {
  const shuffled = [...array].sort(() => 0.5 - Math.random())
  return shuffled.slice(0, count)
}



const decreaseQuantity = () => {
  if (quantity.value > 1) {
    quantity.value--
  }
}

const increaseQuantity = () => {
  if (product.value && quantity.value < Math.min(product.value.stock, 999)) {
    quantity.value++
  }
}

const addToCart = async (productParam) => {
  try {
    // 1. 参数检查
    if (!productParam) {
      console.error('addToCart: 商品参数为空')
      ElMessage.error('商品信息错误')
      return
    }

    // 使用局部变量，避免混淆
    const productItem = productParam

    // 2. 商品数据完整性检查
    if (!productItem.id) {
      console.error('addToCart: 商品ID不存在', productItem)
      ElMessage.error('商品信息不完整')
      return
    }

    // 3. 用户登录检查
    if (!authStore.user) {
      ElMessage.warning('请先登录')
      router.push('/login')
      return
    }

    // 4. 商品状态检查
    if (productItem.stock <= 0) {
      ElMessage.warning('商品库存不足')
      return
    }

    if (productItem.status !== 1) {
      ElMessage.warning('商品已下架')
      return
    }

    // 5. 获取用户ID
    const userId = authStore.user.id
    if (!userId) {
      ElMessage.error('用户信息错误')
      return
    }

    console.log('加入购物车请求参数:', {
      userId,
      productId: productItem.id,
      productName: productItem.name,
      quantity: 1
    })

    // 6. 调用API
    const response = await cartApi.addToCart(userId, productItem.id, 1)
    console.log('加入购物车响应:', response)

    // 7. 处理响应
    if (!response) {
      ElMessage.error('服务器无响应')
      return
    }

    // 检查状态码
    const successCodes = [200, 201]
    if (successCodes.includes(response.status)) {
      ElMessage.success('已加入购物车')
      return
    }

    // 检查响应数据
    if (response.data) {
      // 根据不同数据结构判断成功
      if (response.data.success === true ||
          response.data.code === 200 ||
          response.data.status === 'success') {
        ElMessage.success('已加入购物车')
        return
      }

      // 显示后端返回的错误信息
      const errorMsg = response.data.message ||
          response.data.msg ||
          response.data.error ||
          '加入购物车失败'
      ElMessage.error(errorMsg)
    } else {
      ElMessage.error('加入购物车失败，请稍后重试')
    }

  } catch (error) {
    console.error('加入购物车异常:', error)

    // 详细的错误处理
    if (error.response) {
      // 服务器响应了错误状态码
      console.error('响应数据:', error.response.data)
      console.error('状态码:', error.response.status)

      const errorMsg = error.response.data?.message ||
          error.response.data?.msg ||
          `服务器错误: ${error.response.status}`
      ElMessage.error(errorMsg)
    } else if (error.request) {
      // 请求已发送但无响应
      console.error('请求数据:', error.request)
      ElMessage.error('网络错误，请检查网络连接')
    } else {
      // 请求配置出错
      console.error('错误配置:', error.message)
      ElMessage.error('请求配置错误: ' + error.message)
    }
  }
}

const buyNow = async () => {
  if (!product.value) return

  // 检查用户是否登录
  if (!authStore.user) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  buyLoading.value = true
  try {
    const userId = authStore.user.id

    // 先加入购物车
    const cartResponse = await cartApi.addToCart(userId, product.value.id, quantity.value)

    if (cartResponse.data?.success) {
      // 跳转到结算页面
      router.push('/user/checkout')
    } else {
      ElMessage.error(cartResponse.data?.message || '无法购买商品')
    }
  } catch (error) {
    console.error('立即购买失败:', error)
    ElMessage.error('立即购买失败: ' + (error.response?.data?.message || error.message))
  } finally {
    buyLoading.value = false
  }
}

const goToProductDetail = (productId) => {
  router.push(`/user/products/${productId}`)
}

const goToProducts = () => {
  router.push('/user/products')
}

onMounted(() => {
  loadProduct()
})
</script>

<style scoped lang="scss">
.product-detail {
  padding: 20px;

  .breadcrumb {
    margin-bottom: 24px;
  }

  .detail-container {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 40px;
    margin-bottom: 40px;
    background: white;
    padding: 30px;
    border-radius: 8px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);

    @media (max-width: 992px) {
      grid-template-columns: 1fr;
    }

    .product-images {
      .main-image {
        width: 100%;
        height: 400px;
        margin-bottom: 10px;
        border-radius: 8px;
        overflow: hidden;
        background-color: #f5f7fa;
        display: flex;
        align-items: center;
        justify-content: center;

        .image-preview {
          width: 100%;
          height: 100%;
          max-width: 100%;
          max-height: 100%;
        }

        .image-error {
          display: flex;
          flex-direction: column;
          align-items: center;
          justify-content: center;
          color: #909399;
          font-size: 14px;

          .el-icon {
            font-size: 60px;
            margin-bottom: 10px;
          }
        }
      }

      .image-tip {
        text-align: center;
        color: #909399;
        font-size: 14px;
        padding: 10px;
        background: #f5f7fa;
        border-radius: 4px;
      }
    }

    .product-info {
      .product-name {
        margin: 0 0 20px;
        font-size: 24px;
        color: var(--text-primary);
        font-weight: bold;
        line-height: 1.4;
      }

      .status-warning {
        margin-bottom: 20px;
      }

      .product-meta {
        display: flex;
        align-items: center;
        gap: 30px;
        margin-bottom: 30px;
        padding-bottom: 20px;
        border-bottom: 1px solid var(--border-color);

        .current-price {
          font-size: 28px;
          font-weight: bold;
          color: var(--primary-color);
        }

        .product-stock {
          font-size: 16px;
          color: var(--text-secondary);
        }

        .low-stock {
          color: var(--warning-color);
          font-weight: bold;
        }
      }

      .product-description {
        margin-bottom: 30px;
        padding-bottom: 20px;
        border-bottom: 1px solid var(--border-color-light);

        h3 {
          margin: 0 0 12px;
          font-size: 16px;
          color: var(--text-primary);
        }

        p {
          margin: 0;
          font-size: 14px;
          color: var(--text-secondary);
          line-height: 1.6;
        }
      }

      .quantity-selector {
        margin-bottom: 30px;

        h3 {
          margin: 0 0 12px;
          font-size: 16px;
          color: var(--text-primary);
        }

        .quantity-control {
          display: flex;
          align-items: center;
          gap: 10px;
          margin-bottom: 10px;

          .el-input-number {
            width: 120px;
          }
        }

        .stock-tips {
          font-size: 14px;
          color: var(--text-secondary);

          &.error {
            color: var(--danger-color);
            font-weight: bold;
          }
        }
      }

      .action-buttons {
        display: flex;
        gap: 16px;
        margin-bottom: 30px;

        .el-button {
          flex: 1;
          height: 48px;
          font-size: 16px;
        }
      }

      .product-services {
        display: grid;
        grid-template-columns: repeat(2, 1fr);
        gap: 16px;

        @media (max-width: 768px) {
          grid-template-columns: 1fr;
        }

        .service-item {
          display: flex;
          align-items: center;
          gap: 8px;
          font-size: 14px;
          color: var(--text-secondary);

          .el-icon {
            color: var(--success-color);
          }
        }
      }
    }
  }

  .product-detail-content {
    background: white;
    padding: 30px;
    border-radius: 8px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
    margin-bottom: 40px;

    :deep(.el-tabs__header) {
      margin: 0 0 20px;
    }

    .detail-content {
      min-height: 200px;
      padding: 20px;

      .description-section {
        h3 {
          margin: 0 0 16px;
          font-size: 18px;
          color: var(--text-primary);
        }

        p {
          margin: 0;
          font-size: 14px;
          color: var(--text-secondary);
          line-height: 1.8;
        }
      }

      .no-detail {
        padding: 40px 0;
      }
    }

    .recommend-content {
      .products-grid {
        display: grid;
        grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
        gap: 20px;

        .product-card {
          background: #fff;
          border-radius: 8px;
          overflow: hidden;
          border: 1px solid var(--border-color);
          cursor: pointer;
          transition: all 0.3s;

          &:hover {
            transform: translateY(-4px);
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
          }

          .product-image {
            height: 160px;
            background: #f5f7fa;
            position: relative;

            .el-image {
              width: 100%;
              height: 100%;
            }

            .image-error-small {
              display: flex;
              align-items: center;
              justify-content: center;
              width: 100%;
              height: 100%;
              color: #909399;

              .el-icon {
                font-size: 40px;
              }
            }
          }

          .product-info {
            padding: 12px;

            .product-name {
              margin: 0 0 8px;
              font-size: 14px;
              color: var(--text-primary);
              line-height: 1.4;
              height: 40px;
              overflow: hidden;
              display: -webkit-box;
              -webkit-line-clamp: 2;
              -webkit-box-orient: vertical;
            }

            .product-price {
              font-size: 16px;
              font-weight: bold;
              color: var(--primary-color);
            }
          }
        }
      }

      .no-recommend {
        padding: 40px 0;
      }
    }
  }
}

.loading-state {
  padding: 40px;
}

.error-state {
  text-align: center;
  padding: 60px 20px;

  .error-actions {
    margin-top: 20px;
  }
}

@media (max-width: 768px) {
  .product-detail {
    padding: 16px;

    .detail-container {
      padding: 20px;
      gap: 20px;

      .product-images {
        .main-image {
          height: 300px;
        }
      }

      .action-buttons {
        flex-direction: column;
      }
    }

    .product-detail-content {
      padding: 20px;
    }
  }
}
</style>