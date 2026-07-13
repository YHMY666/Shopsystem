<template>
  <div class="product-management">
    <div class="page-header">
      <h2 class="page-title">商品管理</h2>
      <div class="header-actions">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增商品
        </el-button>
      </div>
    </div>

    <!-- 搜索区域 -->
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="商品名称">
          <el-input v-model="searchForm.name" placeholder="请输入商品名称" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 商品列表 -->
    <el-card>
      <el-table
          :data="productList"
          v-loading="loading"
          style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="商品名称" width="180" />
        <el-table-column prop="price" label="价格" width="120">
          <template #default="{ row }">
            ¥{{ row.price?.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status ? 'success' : 'info'">
              {{ row.status ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="created_time" label="创建时间" width="180" />
        <el-table-column prop="updated_time" label="更新时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="text" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button
                type="text"
                size="small"
                @click="handleToggleStatus(row)"
                :style="{ color: row.status ? '#f56c6c' : '#67c23a' }"
            >
              {{ row.status ? '下架' : '上架' }}
            </el-button>
            <el-popconfirm
                title="确定要删除该商品吗？"
                @confirm="handleDelete(row.id)"
            >
              <template #reference>
                <el-button type="text" size="small" style="color: #f56c6c">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <CommonPagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          @current-change="handlePageChange"
          @size-change="handleSizeChange"
          class="pagination-wrapper"
      />
    </el-card>

    <!-- 商品表单对话框 -->
    <el-dialog
        v-model="formDialog.visible"
        :title="formDialog.title"
        width="600px"
        destroy-on-close
    >
      <ProductForm
          v-if="formDialog.visible"
          :data="formDialog.data"
          @submit="handleFormSubmit"
          @cancel="formDialog.visible = false"
      />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import CommonPagination from '@/components/common/Pagination.vue'
import ProductForm from './components/ProductForm.vue'
import { productApi } from '@/api/product'

const loading = ref(false)

const searchForm = reactive({
  name: '',
  status: null
})

const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

const productList = ref([])

const formDialog = reactive({
  visible: false,
  title: '',
  data: null
})

const handleSearch = () => {
  pagination.currentPage = 1
  loadProducts()
}

const handleReset = () => {
  Object.assign(searchForm, {
    name: '',
    status: null
  })
  handleSearch()
}

const handlePageChange = (page) => {
  pagination.currentPage = page
  loadProducts()
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  pagination.currentPage = 1
  loadProducts()
}

const handleAdd = () => {
  formDialog.title = '新增商品'
  formDialog.data = null
  formDialog.visible = true
}

const handleEdit = (product) => {
  formDialog.title = '编辑商品'
  formDialog.data = { ...product }
  formDialog.visible = true
}

const handleToggleStatus = async (product) => {
  try {
    const newStatus = product.status ? 0 : 1 // 状态切换：1为上架，0为下架

    const response = await productApi.update(product.id, {
      ...product,
      status: newStatus
    })

    if (response.status === 200 || response.data?.success) {
      product.status = newStatus
      ElMessage.success(newStatus ? '商品已上架' : '商品已下架')
      loadProducts()
    } else {
      ElMessage.error(response.data?.message || '操作失败')
    }
  } catch (error) {
    console.error('上架/下架失败:', error)
    ElMessage.error('操作失败: ' + (error.message || '网络错误'))
  }
}

const handleDelete = async (id) => {
  try {
    const response = await productApi.deleteById(id)
    if (response.status === 200) {
      ElMessage.success('删除成功')
      loadProducts()
    } else {
      ElMessage.error(response.data?.message || '删除失败')
    }
  } catch (error) {
    console.error('删除失败:', error)
    ElMessage.error('删除失败: ' + (error.message || '网络错误'))
  }
}

const handleFormSubmit = async (formData) => {
  try {
    if (formData.id) {
      // 更新商品
      const updateData = {
        name: formData.name,
        price: formData.price,
        stock: formData.stock,
        status: formData.status, // 已经是数字类型
        image: formData.image || null
      }
      const response = await productApi.update(formData.id, updateData)
      if (response.status === 200 || response.data?.success) {
        ElMessage.success('更新成功')
        formDialog.visible = false
        loadProducts()
      } else {
        ElMessage.error(response.data?.message || '更新失败')
      }
    } else {
      // 创建商品 - 确保包含所有必要字段
      const createData = {
        name: formData.name,
        price: formData.price,
        stock: formData.stock,
        status: formData.status, // 已经是数字类型
        image: formData.image || null
      }

      console.log('创建商品数据:', createData)

      const response = await productApi.create(createData)
      console.log('创建商品响应:', response)

      if (response.status === 200 || response.data?.success) {
        ElMessage.success('创建成功')
        formDialog.visible = false
        loadProducts()
      } else {
        const errorMsg = response.data?.message || response.data || '创建失败'
        ElMessage.error(errorMsg)
      }
    }
  } catch (error) {
    console.error('操作失败:', error)
    ElMessage.error('操作失败: ' + (error.message || '网络错误'))
  }
}

const loadProducts = async () => {
  loading.value = true
  try {
    const response = await productApi.getAll()

    if (response.data) {
      let products = response.data

      // 过滤数据
      if (searchForm.name) {
        products = products.filter(product =>
            product.name && product.name.toLowerCase().includes(searchForm.name.toLowerCase())
        )
      }

      if (searchForm.status !== null) {
        products = products.filter(product => product.status === searchForm.status)
      }

      // 分页处理
      const start = (pagination.currentPage - 1) * pagination.pageSize
      const end = start + pagination.pageSize
      productList.value = products.slice(start, end)
      pagination.total = products.length
    }
  } catch (error) {
    console.error('加载商品失败:', error)
    ElMessage.error('加载商品失败: ' + error.message)
    productList.value = []
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadProducts()
})
</script>

<style scoped lang="scss">
.product-management {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;

    .page-title {
      margin: 0;
      font-size: 24px;
      color: var(--text-primary);
    }
  }

  .search-card {
    margin-bottom: 16px;
  }

  .pagination-wrapper {
    margin-top: 20px;
  }
}
</style>