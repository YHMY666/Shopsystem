<template>
  <div class="products-page">
    <!-- 搜索和筛选 -->
    <div class="search-filter">
      <div class="search-box">
        <el-input
            v-model="searchKeyword"
            placeholder="搜索商品..."
            size="large"
            @keyup.enter="handleSearch"
        >
          <template #append>
            <el-button @click="handleSearch">
              <el-icon><Search /></el-icon>
            </el-button>
          </template>
        </el-input>
      </div>

      <div class="filter-options">
        <el-row :gutter="20">
          <el-col :xs="24" :sm="8" :md="6">
            <el-select
                v-model="filters.status"
                placeholder="商品状态"
                clearable
                @change="handleFilter"
            >
              <el-option label="上架商品" :value="1" />
              <el-option label="下架商品" :value="0" />
              <el-option label="全部商品" :value="null" />
            </el-select>
          </el-col>
          <el-col :xs="24" :sm="8" :md="6">
            <el-select
                v-model="filters.sortBy"
                placeholder="排序方式"
                clearable
                @change="handleFilter"
            >
              <el-option label="价格从低到高" value="price_asc" />
              <el-option label="价格从高到低" value="price_desc" />
              <el-option label="库存从多到少" value="stock_desc" />
              <el-option label="库存从少到多" value="stock_asc" />
            </el-select>
          </el-col>
          <el-col :xs="24" :sm="8" :md="6">
            <el-input-number
                v-model="filters.minPrice"
                :min="0"
                :precision="2"
                placeholder="最低价"
                @change="handleFilter"
            />
          </el-col>
          <el-col :xs="24" :sm="8" :md="6">
            <el-input-number
                v-model="filters.maxPrice"
                :min="0"
                :precision="2"
                placeholder="最高价"
                @change="handleFilter"
            />
          </el-col>
        </el-row>
      </div>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <el-skeleton :rows="6" animated />
    </div>

    <!-- 商品列表 -->
    <div class="products-container" v-else>
      <div class="products-grid" v-if="products.length > 0">
        <div
            class="product-card"
            v-for="product in products"
            :key="product.id"
            @click="goToProductDetail(product.id)"
        >
          <div class="product-image">
            <el-image
                :src="getProductImage(product)"
                :alt="product.name"
                fit="cover"
                class="product-img"
            >
              <template #error>
                <div class="image-error">
                  <el-icon><Picture /></el-icon>
                </div>
              </template>
            </el-image>
            <div class="product-badges">
              <el-tag v-if="product.stock <= 10 && product.stock > 0" type="warning" size="small">
                仅剩{{ product.stock }}件
              </el-tag>
              <el-tag v-if="product.stock <= 0" type="danger" size="small">售罄</el-tag>
              <el-tag v-if="product.status !== 1" type="info" size="small">下架</el-tag>
            </div>
          </div>
          <div class="product-info">
            <h3 class="product-name">{{ product.name }}</h3>
            <p class="product-desc">{{ product.description || '暂无商品描述' }}</p>
            <div class="product-meta">
              <div class="product-price">
                <span class="current-price">¥{{ Number(product.price)?.toFixed(2) }}</span>
              </div>
              <div class="product-stock">
                <span>库存: {{ product.stock }}件</span>
              </div>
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
              <el-button
                  type="success"
                  size="small"
                  plain
                  @click.stop="goToProductDetail(product.id)"
              >
                查看详情
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <div class="empty-state" v-else>
        <el-empty description="没有找到相关商品" />
        <div class="empty-actions">
          <el-button type="primary" @click="resetFilters">重置筛选条件</el-button>
        </div>
      </div>
    </div>

    <!-- 分页 -->
    <div class="pagination-wrapper" v-if="products.length > 0 && pagination.total > pagination.pageSize">
      <CommonPagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          @current-change="handlePageChange"
          @size-change="handleSizeChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, ShoppingCart, Picture } from '@element-plus/icons-vue'
import CommonPagination from '@/components/common/Pagination.vue'
import { productApi } from '@/api/product'
import { cartApi } from '@/api/cart'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const searchKeyword = ref('')
const loading = ref(false)

// 筛选条件
const filters = reactive({
  status: 1, // 默认只显示上架商品
  sortBy: '',
  minPrice: null,
  maxPrice: null
})

// 默认商品图片
const getDefaultImage = (item) => {
  return `https://picsum.photos/400/300?random=${item.id || 0}`
}

const products = ref([])

// 分页
const pagination = reactive({
  currentPage: 1,
  pageSize: 12,
  total: 0
})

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

// 搜索处理
const handleSearch = () => {
  pagination.currentPage = 1
  loadProducts()
}

// 筛选处理
const handleFilter = () => {
  pagination.currentPage = 1
  loadProducts()
}

// 重置筛选条件
const resetFilters = () => {
  searchKeyword.value = ''
  filters.status = 1
  filters.sortBy = ''
  filters.minPrice = null
  filters.maxPrice = null
  pagination.currentPage = 1
  loadProducts()
}

// 分页处理
const handlePageChange = (page) => {
  pagination.currentPage = page
  loadProducts()
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  pagination.currentPage = 1
  loadProducts()
}

// 跳转到商品详情
const goToProductDetail = (productId) => {
  router.push(`/user/products/${productId}`)
}

// 加入购物车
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
// 加载商品数据
const loadProducts = async () => {
  loading.value = true

  try {
    let productList = []

    console.log('开始加载商品数据...')
    console.log('筛选条件:', filters)
    console.log('搜索关键词:', searchKeyword.value)

    // 如果有搜索关键词，使用搜索API
    if (searchKeyword.value.trim()) {
      console.log('使用搜索API')
      const searchResponse = await productApi.searchByName(searchKeyword.value.trim())
      console.log('搜索响应:', searchResponse)

      // 直接使用返回的数组
      if (Array.isArray(searchResponse.data)) {
        productList = searchResponse.data
      } else {
        productList = []
      }
    } else {
      console.log('使用商品列表API')

      // 根据测试，getAll和getByStatus都直接返回数组
      if (filters.status === null || filters.status === undefined) {
        // 获取所有商品
        const allResponse = await productApi.getAll()
        console.log('所有商品响应:', allResponse)

        if (Array.isArray(allResponse.data)) {
          productList = allResponse.data
        } else {
          productList = []
        }
      } else {
        // 根据状态获取商品
        const statusResponse = await productApi.getByStatus(filters.status)
        console.log('按状态获取响应:', statusResponse)

        if (Array.isArray(statusResponse.data)) {
          productList = statusResponse.data
        } else {
          productList = []
        }
      }
    }

    console.log('原始商品数据:', productList)

    // 格式化商品数据
    let formattedProducts = productList.map(product => ({
      ...product,
      id: Number(product.id) || 0,
      price: Number(product.price) || 0,
      stock: Number(product.stock) || 0,
      status: Number(product.status) || 0,
      name: product.name || '未命名商品',
      description: product.description || '',
      // 如果没有图片字段，添加默认图片
      image: product.image || null
    }))

    console.log('格式化后的商品:', formattedProducts)
    console.log('商品数量:', formattedProducts.length)

    // 应用价格筛选
    if (filters.minPrice !== null) {
      formattedProducts = formattedProducts.filter(product => product.price >= filters.minPrice)
      console.log('价格筛选后:', formattedProducts.length)
    }
    if (filters.maxPrice !== null) {
      formattedProducts = formattedProducts.filter(product => product.price <= filters.maxPrice)
      console.log('最高价筛选后:', formattedProducts.length)
    }

    // 应用排序
    if (filters.sortBy) {
      formattedProducts.sort((a, b) => {
        switch (filters.sortBy) {
          case 'price_asc':
            return a.price - b.price
          case 'price_desc':
            return b.price - a.price
          case 'stock_desc':
            return b.stock - a.stock
          case 'stock_asc':
            return a.stock - b.stock
          default:
            return 0
        }
      })
    }

    // 计算总数
    pagination.total = formattedProducts.length
    console.log('商品总数:', pagination.total)

    // 分页处理
    const start = (pagination.currentPage - 1) * pagination.pageSize
    const end = start + pagination.pageSize
    products.value = formattedProducts.slice(start, end)

    console.log('最终显示的商品:', products.value)

    if (formattedProducts.length === 0) {
      console.warn('没有获取到商品数据')
      if (searchKeyword.value.trim()) {
        ElMessage.info(`没有找到包含"${searchKeyword.value}"的商品`)
      } else if (filters.status !== null) {
        ElMessage.info(`没有${filters.status === 1 ? '上架' : '下架'}商品`)
      } else {
        ElMessage.info('暂时没有商品')
      }
    } else {
      ElMessage.success(`加载了 ${formattedProducts.length} 件商品`)
    }

  } catch (error) {
    console.error('加载商品列表失败:', error)
    console.error('错误详情:', error.response?.data || error.message)
    ElMessage.error('加载商品列表失败: ' + (error.response?.data?.message || error.message))
    products.value = []
    pagination.total = 0
  } finally {
    loading.value = false
  }
}

// 监听路由参数变化（如果有分类参数）
watch(() => router.currentRoute.value.query, (query) => {
  // 可以根据路由参数设置筛选条件
  // 例如：/user/products?status=1
  if (query.status !== undefined) {
    filters.status = parseInt(query.status) || 1
  }
  loadProducts()
}, { immediate: true })

onMounted(() => {
  loadProducts()
})
</script>

<style scoped lang="scss">
.products-page {
  padding: 20px;

  .search-filter {
    margin-bottom: 30px;

    .search-box {
      max-width: 600px;
      margin: 0 auto 24px;
    }

    .filter-options {
      .el-select, .el-input-number {
        width: 100%;
      }
    }
  }

  .loading-container {
    padding: 40px 0;
  }

  .products-container {
    min-height: 500px;

    .products-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
      gap: 24px;

      .product-card {
        background: white;
        border-radius: 8px;
        overflow: hidden;
        box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
        transition: all 0.3s;
        cursor: pointer;

        &:hover {
          transform: translateY(-4px);
          box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
        }

        .product-image {
          position: relative;
          height: 200px;
          overflow: hidden;
          background-color: #f5f7fa;

          .product-img {
            width: 100%;
            height: 100%;
          }

          .image-error {
            display: flex;
            align-items: center;
            justify-content: center;
            width: 100%;
            height: 100%;
            color: #909399;

            .el-icon {
              font-size: 60px;
            }
          }

          .product-badges {
            position: absolute;
            top: 10px;
            left: 10px;
            display: flex;
            flex-direction: column;
            gap: 5px;
          }
        }

        .product-info {
          padding: 20px;

          .product-name {
            margin: 0 0 8px;
            font-size: 16px;
            color: var(--text-primary);
            font-weight: 600;
            height: 24px;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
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
            line-height: 1.4;
          }

          .product-meta {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 16px;

            .product-price {
              .current-price {
                font-size: 20px;
                font-weight: bold;
                color: var(--primary-color);
              }
            }

            .product-stock {
              font-size: 12px;
              color: var(--text-secondary);
            }
          }

          .product-actions {
            display: flex;
            gap: 8px;

            .el-button {
              flex: 1;
            }
          }
        }
      }
    }

    .empty-state {
      padding: 60px 0;
      text-align: center;

      .empty-actions {
        margin-top: 20px;
      }
    }
  }

  .pagination-wrapper {
    margin-top: 40px;
    display: flex;
    justify-content: center;
  }
}

@media (max-width: 768px) {
  .products-page {
    padding: 16px;

    .products-container {
      .products-grid {
        grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
        gap: 16px;

        .product-card {
          .product-image {
            height: 150px;
          }

          .product-info {
            padding: 12px;

            .product-actions {
              flex-direction: column;

              .el-button {
                width: 100%;
              }
            }
          }
        }
      }
    }
  }
}
</style>