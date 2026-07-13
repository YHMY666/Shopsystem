<template>
  <div class="order-management">
    <div class="page-header">
      <h2 class="page-title">订单管理</h2>
    </div>

    <!-- 搜索区域 -->
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="订单号">
          <el-input v-model="searchForm.orderNo" placeholder="请输入订单号" clearable />
        </el-form-item>
        <el-form-item label="用户">
          <el-input v-model="searchForm.username" placeholder="请输入用户名" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="待支付" :value="0" />
            <el-option label="已支付" :value="1" />
            <el-option label="已发货" :value="2" />
            <el-option label="已完成" :value="3" />
            <el-option label="已取消" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期范围">
          <el-date-picker
              v-model="searchForm.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 订单列表 -->
    <el-card>
      <el-table
          :data="orderList"
          v-loading="loading"
          style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="username" label="用户" width="120" />
        <el-table-column prop="totalAmount" label="金额" width="120">
          <template #default="{ row }">
            ¥{{ row.totalAmount?.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="下单时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="text" size="small" @click="handleView(row)">查看详情</el-button>
            <el-button v-if="row.status === 0" type="text" size="small" @click="handleConfirmPayment(row)">
              确认支付
            </el-button>
            <el-button v-if="row.status === 1" type="text" size="small" @click="handleShip(row)">
              发货
            </el-button>
            <el-button v-if="row.status === 2" type="text" size="small" @click="handleComplete(row)">
              完成订单
            </el-button>
            <el-button v-if="row.status <= 1" type="text" size="small" style="color: #f56c6c" @click="handleCancel(row)">
              取消订单
            </el-button>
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

    <!-- 订单详情对话框 -->
    <el-dialog
        v-model="detailDialog.visible"
        title="订单详情"
        width="800px"
        destroy-on-close
    >
      <OrderDetail
          v-if="detailDialog.visible"
          :order-id="detailDialog.orderId"
      />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import CommonPagination from '@/components/common/Pagination.vue'
import OrderDetail from './components/OrderDetail.vue'
import { orderApi } from '@/api/order'

const loading = ref(false)

const searchForm = reactive({
  orderNo: '',
  username: '',
  status: null,
  dateRange: []
})

const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

const orderList = ref([])

const detailDialog = reactive({
  visible: false,
  orderId: null
})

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

const handleSearch = () => {
  pagination.currentPage = 1
  loadOrders()
}

const handleReset = () => {
  Object.assign(searchForm, {
    orderNo: '',
    username: '',
    status: null,
    dateRange: []
  })
  handleSearch()
}

const handlePageChange = (page) => {
  pagination.currentPage = page
  loadOrders()
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  loadOrders()
}

const handleView = (order) => {
  detailDialog.orderId = order.id
  detailDialog.visible = true
}

const handleConfirmPayment = async (order) => {
  try {
    const response = await orderApi.updateStatus(order.id, 1)
    if (response.data?.success) {
      order.status = 1
      ElMessage.success('确认支付成功')
    } else {
      ElMessage.error(response.data?.message || '操作失败')
    }
  } catch (error) {
    ElMessage.error('操作失败: ' + error.message)
  }
}

const handleShip = async (order) => {
  try {
    const response = await orderApi.updateStatus(order.id, 2)
    if (response.data?.success) {
      order.status = 2
      ElMessage.success('发货成功')
    } else {
      ElMessage.error(response.data?.message || '操作失败')
    }
  } catch (error) {
    ElMessage.error('操作失败: ' + error.message)
  }
}

const handleComplete = async (order) => {
  try {
    const response = await orderApi.updateStatus(order.id, 3)
    if (response.data?.success) {
      order.status = 3
      ElMessage.success('订单完成')
    } else {
      ElMessage.error(response.data?.message || '操作失败')
    }
  } catch (error) {
    ElMessage.error('操作失败: ' + error.message)
  }
}

const handleCancel = async (order) => {
  try {
    const response = await orderApi.updateStatus(order.id, 4)
    if (response.data?.success) {
      order.status = 4
      ElMessage.success('订单已取消')
    } else {
      ElMessage.error(response.data?.message || '操作失败')
    }
  } catch (error) {
    ElMessage.error('操作失败: ' + error.message)
  }
}

const loadOrders = async () => {
  loading.value = true
  try {
    // 先获取所有订单
    const response = await orderApi.getAll()
    if (response.data) {
      let orders = response.data || []

      // 应用过滤条件
      if (searchForm.orderNo) {
        orders = orders.filter(order =>
            order.orderNo && order.orderNo.includes(searchForm.orderNo)
        )
      }

      if (searchForm.username) {
        orders = orders.filter(order =>
            order.user?.username && order.user.username.includes(searchForm.username)
        )
      }

      if (searchForm.status !== null) {
        orders = orders.filter(order => order.status === searchForm.status)
      }

      if (searchForm.dateRange && searchForm.dateRange.length === 2) {
        const [startDate, endDate] = searchForm.dateRange
        orders = orders.filter(order => {
          const orderDate = new Date(order.createdAt).toISOString().split('T')[0]
          return orderDate >= startDate && orderDate <= endDate
        })
      }

      // 分页处理
      const start = (pagination.currentPage - 1) * pagination.pageSize
      const end = start + pagination.pageSize
      orderList.value = orders.slice(start, end)
      pagination.total = orders.length
    }
  } catch (error) {
    // 使用模拟数据
    orderList.value = [
      {
        id: 1,
        orderNo: '202312270001',
        username: '张三',
        totalAmount: 1299.00,
        status: 1,
        createdAt: '2023-12-27 10:30:25',
        user: { username: '张三' }
      },
      {
        id: 2,
        orderNo: '202312270002',
        username: '李四',
        totalAmount: 459.00,
        status: 2,
        createdAt: '2023-12-27 09:15:10',
        user: { username: '李四' }
      },
      {
        id: 3,
        orderNo: '202312270003',
        username: '王五',
        totalAmount: 2999.00,
        status: 0,
        createdAt: '2023-12-27 08:45:30',
        user: { username: '王五' }
      }
    ]
    pagination.total = 3
    ElMessage.error('加载失败: ' + error.message)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped lang="scss">
.order-management {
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