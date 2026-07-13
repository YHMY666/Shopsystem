<template>
  <div class="user-home">
    <!-- 轮播图 -->
    <el-carousel height="400px" class="banner-carousel">
      <el-carousel-item v-for="item in banners" :key="item.id">
        <div class="banner-item" :style="{ backgroundImage: `url(${item.image})` }">
          <div class="banner-content">
            <h2 class="banner-title">{{ item.title }}</h2>
            <p class="banner-desc">{{ item.description }}</p>
            <el-button type="primary" size="large" @click="goToProducts">立即购买</el-button>
          </div>
        </div>
      </el-carousel-item>
    </el-carousel>

    <!-- 热门商品 -->
    <div class="section hot-products">
      <div class="section-header">
        <h2 class="section-title">热门商品</h2>
        <router-link to="/user/products" class="view-all">查看全部</router-link>
      </div>
      <div v-if="loading.hot" class="loading-container">
        <el-skeleton :rows="3" animated />
      </div>
      <div v-else class="products-grid">
        <div class="product-card" v-for="product in hotProducts" :key="product.id" @click="goToProductDetail(product.id)">
          <div class="product-image">
            <img :src="product.image || defaultImage" :alt="product.name" />
            <div class="product-status">
              <el-tag v-if="product.stock <= 0" type="danger" size="small">售罄</el-tag>
              <el-tag v-else-if="product.status !== 1" type="info" size="small">下架</el-tag>
            </div>
          </div>
          <div class="product-info">
            <h3 class="product-name">{{ product.name }}</h3>
            <p class="product-desc">{{ product.description || '暂无描述' }}</p>
            <div class="product-price">
              <span class="current-price">¥{{ Number(product.price)?.toFixed(2) }}</span>
            </div>
            <div class="product-actions">
              <el-button
                  type="primary"
                  size="small"
                  @click.stop="addToCart(product)"
                  :disabled="product.stock <= 0 || product.status !== 1"
              >
                <el-icon><ShoppingCart /></el-icon>
                加入购物车
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 分类推荐 -->
    <div class="section categories">
      <div class="section-header">
        <h2 class="section-title">商品分类</h2>
      </div>
      <div class="categories-grid">
        <div class="category-card" v-for="category in categories" :key="category.id" @click="goToCategory(category.id)">
          <div class="category-icon">
            <el-icon :size="40"><component :is="category.icon" /></el-icon>
          </div>
          <h3 class="category-name">{{ category.name }}</h3>
          <p class="category-count">{{ category.count }}件商品</p>
        </div>
      </div>
    </div>

    <!-- 新品上市 -->
    <div class="section new-products">
      <div class="section-header">
        <h2 class="section-title">新品上市</h2>
      </div>
      <div v-if="loading.new" class="loading-container">
        <el-skeleton :rows="3" animated />
      </div>
      <div v-else class="products-grid">
        <div class="product-card" v-for="product in newProducts" :key="product.id" @click="goToProductDetail(product.id)">
          <div class="product-image">
            <img :src="product.image || defaultImage" :alt="product.name" />
            <el-tag type="success" size="small" class="new-tag">新品</el-tag>
          </div>
          <div class="product-info">
            <h3 class="product-name">{{ product.name }}</h3>
            <p class="product-desc">{{ product.description || '暂无描述' }}</p>
            <div class="product-price">
              <span class="current-price">¥{{ Number(product.price)?.toFixed(2) }}</span>
            </div>
            <div class="product-actions">
              <el-button
                  type="primary"
                  size="small"
                  @click.stop="addToCart(product)"
                  :disabled="product.stock <= 0 || product.status !== 1"
              >
                <el-icon><ShoppingCart /></el-icon>
                加入购物车
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, markRaw } from 'vue'  // 添加 markRaw 导入
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ShoppingCart, Phone, Monitor, Watch, Camera, Headset } from '@element-plus/icons-vue'
import { productApi } from '@/api/product'
import { cartApi } from '@/api/cart'
import { useAuthStore  } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const banners = ref([
  {
    id: 1,
    title: '新品上市',
    description: '最新款商品，性能全面升级',
    image: 'https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=1920'
  },
  {
    id: 2,
    title: '限时优惠',
    description: '全场商品优惠多多，快来抢购吧！',
    image: 'https://images.unsplash.com/photo-1441986300917-64674bd600d8?w=1920'
  },
  {
    id: 3,
    title: '热销推荐',
    description: '年度热销商品Top10',
    image: 'https://images.unsplash.com/photo-1556742049-0cfed4f6a45d?w=1920'
  }
])

const hotProducts = ref([])
const newProducts = ref([])
const loading = ref({
  hot: true,
  new: true
})

// 默认商品图片
const defaultImage = 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400'

// 分类数据（使用 markRaw 包装图标组件）
const categories = ref([
  { id: 1, name: '手机数码', icon: markRaw(Phone), count: 120 },
  { id: 2, name: '电脑办公', icon: markRaw(Monitor), count: 89 },
  { id: 3, name: '智能穿戴', icon: markRaw(Watch), count: 45 },
  { id: 4, name: '摄影摄像', icon: markRaw(Camera), count: 32 },
  { id: 5, name: '影音娱乐', icon: markRaw(Headset), count: 67 },
])

const goToProducts = () => {
  router.push('/user/products')
}

const goToProductDetail = (productId) => {
  router.push(`/user/products/${productId}`)
}

const goToCategory = (categoryId) => {
  // 这里可以跳转到分类页面或商品列表页面
  router.push(`/user/products?category=${categoryId}`)
}

const addToCart = async (product) => {
  // 检查用户是否登录
  if (!authStore.user) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  // 检查商品状态
  if (product.status !== 1) {
    ElMessage.warning('商品已下架，无法购买')
    return
  }

  // 检查库存
  if (product.stock <= 0) {
    ElMessage.warning('商品库存不足')
    return
  }

  try {
    // 获取当前用户ID
    const userId = authStore.user.id
    console.log('添加购物车参数:', { userId, productId: product.id, quantity: 1 })

    // 调用购物车API添加商品
    const response = await cartApi.addToCart(userId, product.id, 1)
    console.log('购物车API响应:', response)

    if (response.data === true || response.data?.success) {
      ElMessage.success('已成功加入购物车')
    } else if (response.data === false) {
      ElMessage.error('加入购物车失败')
    } else {
      // 根据实际API响应调整
      if (response.data && response.data.success === false) {
        ElMessage.error(response.data.message || '加入购物车失败')
      } else {
        ElMessage.success('已加入购物车')
      }
    }
  } catch (error) {
    console.error('加入购物车失败:', error)
    console.error('错误响应:', error.response?.data)
    ElMessage.error('加入购物车失败: ' + (error.response?.data?.message || error.message))
  }
}

const loadProducts = async () => {
  try {
    loading.value.hot = true
    loading.value.new = true

    // 先尝试获取所有商品看看数据结构
    const allResponse = await productApi.getProductsWithDebug()
    console.log('所有商品响应:', allResponse)

    if (allResponse.data && Array.isArray(allResponse.data)) {
      // 过滤出上架商品（status=1）
      const availableProducts = allResponse.data.filter(product => {
        const status = Number(product.status)
        console.log(`商品 ${product.name} - ID: ${product.id}, status: ${status}`)
        return status === 1
      })

      console.log('上架商品:', availableProducts)

      if (availableProducts.length > 0) {
        // 热门商品：取前8个
        hotProducts.value = availableProducts.slice(0, 8).map(product => ({
          id: Number(product.id),
          name: product.name || '未命名商品',
          price: Number(product.price) || 0,
          stock: Number(product.stock) || 0,
          status: Number(product.status) || 0,
          description: product.description || '',
          image: product.image || defaultImage
        }))

        // 新品上市：随机取8个
        newProducts.value = [...availableProducts]
            .sort(() => Math.random() - 0.5)
            .slice(0, 8)
            .map(product => ({
              id: Number(product.id),
              name: product.name || '未命名商品',
              price: Number(product.price) || 0,
              stock: Number(product.stock) || 0,
              status: Number(product.status) || 0,
              description: product.description || '',
              image: product.image || defaultImage
            }))
      } else {
        hotProducts.value = []
        newProducts.value = []
        ElMessage.warning('暂无上架商品')
      }
    } else if (allResponse.data && allResponse.data.data) {
      // 如果返回的是 {data: [...]} 格式
      const productList = allResponse.data.data || []
      const availableProducts = productList.filter(product => {
        const status = Number(product.status)
        return status === 1
      })

      // ... 同样的处理逻辑
    } else {
      // 尝试备用方法：直接调用 getAvailableProducts
      try {
        const availableResponse = await productApi.getAvailableProducts()
        console.log('可用商品响应:', availableResponse)

        let productList = []
        if (availableResponse.data && Array.isArray(availableResponse.data)) {
          productList = availableResponse.data
        } else if (availableResponse.data && availableResponse.data.data) {
          productList = availableResponse.data.data
        }

        if (productList.length > 0) {
          hotProducts.value = productList.slice(0, 8).map(product => ({
            id: Number(product.id),
            name: product.name || '未命名商品',
            price: Number(product.price) || 0,
            stock: Number(product.stock) || 0,
            status: 1, // 因为是可用商品接口，状态肯定是1
            description: product.description || '',
            image: product.image || defaultImage
          }))

          newProducts.value = productList.slice(-8).map(product => ({
            id: Number(product.id),
            name: product.name || '未命名商品',
            price: Number(product.price) || 0,
            stock: Number(product.stock) || 0,
            status: 1,
            description: product.description || '',
            image: product.image || defaultImage
          }))
        }
      } catch (error) {
        console.error('获取可用商品失败:', error)
      }
    }
  } catch (error) {
    console.error('加载商品失败:', error)
    console.error('错误详情:', error.response?.data || error.message)
    ElMessage.error('加载商品失败: ' + (error.message || '网络错误'))
    hotProducts.value = []
    newProducts.value = []
  } finally {
    loading.value.hot = false
    loading.value.new = false
  }
}


onMounted(() => {
  loadProducts()
})
</script>

<style scoped lang="scss">
.user-home {
  .banner-carousel {
    margin-bottom: 40px;

    .banner-item {
      height: 100%;
      background-size: cover;
      background-position: center;
      display: flex;
      align-items: center;
      justify-content: center;

      .banner-content {
        text-align: center;
        color: white;
        background: rgba(0, 0, 0, 0.5);
        padding: 40px;
        border-radius: 8px;

        .banner-title {
          font-size: 36px;
          margin-bottom: 16px;
        }

        .banner-desc {
          font-size: 18px;
          margin-bottom: 24px;
        }
      }
    }
  }

  .section {
    margin-bottom: 60px;

    .section-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 24px;

      .section-title {
        margin: 0;
        font-size: 24px;
        color: var(--text-primary);
      }

      .view-all {
        color: var(--primary-color);
        text-decoration: none;
        font-size: 14px;

        &:hover {
          text-decoration: underline;
        }
      }
    }
  }

  .loading-container {
    padding: 40px 0;
  }

  .products-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
    gap: 24px;

    .product-card {
      background: white;
      border-radius: 8px;
      overflow: hidden;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
      transition: transform 0.3s, box-shadow 0.3s;
      cursor: pointer;

      &:hover {
        transform: translateY(-4px);
        box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
      }

      .product-image {
        position: relative;
        height: 200px;
        overflow: hidden;

        img {
          width: 100%;
          height: 100%;
          object-fit: cover;
          transition: transform 0.3s;
        }

        &:hover img {
          transform: scale(1.05);
        }

        .product-status, .new-tag {
          position: absolute;
          top: 10px;
          right: 10px;
        }
      }

      .product-info {
        padding: 20px;

        .product-name {
          margin: 0 0 8px;
          font-size: 16px;
          color: var(--text-primary);
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
        }

        .product-desc {
          margin: 0 0 12px;
          font-size: 14px;
          color: var(--text-secondary);
          height: 40px;
          overflow: hidden;
          display: -webkit-box;
          -webkit-line-clamp: 2;
          -webkit-box-orient: vertical;
        }

        .product-price {
          margin-bottom: 16px;

          .current-price {
            font-size: 20px;
            font-weight: bold;
            color: var(--primary-color);
          }
        }

        .product-actions {
          display: flex;
          gap: 8px;
        }
      }
    }
  }

  .categories-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
    gap: 24px;

    .category-card {
      background: white;
      border-radius: 8px;
      padding: 30px 20px;
      text-align: center;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
      cursor: pointer;
      transition: transform 0.3s, box-shadow 0.3s;

      &:hover {
        transform: translateY(-4px);
        box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
      }

      .category-icon {
        color: var(--primary-color);
        margin-bottom: 16px;
      }

      .category-name {
        margin: 0 0 8px;
        font-size: 16px;
        color: var(--text-primary);
      }

      .category-count {
        margin: 0;
        font-size: 14px;
        color: var(--text-secondary);
      }
    }
  }
}

@media (max-width: 768px) {
  .user-home {
    .products-grid {
      grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
    }

    .categories-grid {
      grid-template-columns: repeat(3, 1fr);
      gap: 16px;
    }

    .banner-carousel {
      height: 300px;

      .banner-content {
        padding: 20px !important;

        .banner-title {
          font-size: 24px !important;
        }

        .banner-desc {
          font-size: 14px !important;
        }
      }
    }
  }
}
</style>