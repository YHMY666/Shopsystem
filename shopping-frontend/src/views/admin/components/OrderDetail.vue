<template>
  <div class="order-detail" v-loading="loading">
    <!-- 订单基本信息 -->
    <el-descriptions title="订单信息" :column="2" border>
      <el-descriptions-item label="订单号">{{ orderInfo.orderNo }}</el-descriptions-item>
      <el-descriptions-item label="订单状态">
        <el-tag :type="getStatusType(orderInfo.status)">
          {{ getStatusText(orderInfo.status) }}
        </el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="用户名">{{ orderInfo.user?.username }}</el-descriptions-item>
      <el-descriptions-item label="总金额">
        ¥{{ orderInfo.totalAmount?.toFixed(2) }}
      </el-descriptions-item>
      <el-descriptions-item label="下单时间">{{ orderInfo.createdAt }}</el-descriptions-item>
      <el-descriptions-item label="更新时间">{{ orderInfo.updatedAt }}</el-descriptions-item>
    </el-descriptions>

    <!-- 订单项列表 -->
    <div class="order-items-section">
      <h3>订单商品</h3>
      <el-table :data="orderItems" style="width: 100%">
        <el-table-column prop="productName" label="商品名称" />
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column prop="price" label="单价" width="120">
          <template #default="{ row }">
            ¥{{ row.price?.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="totalPrice" label="小计" width="120">
          <template #default="{ row }">
            ¥{{ (row.price * row.quantity)?.toFixed(2) }}
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 订单操作 -->
    <div class="order-actions" v-if="orderInfo.status < 3">
      <el-button type="primary" @click="handleAction" :disabled="isActionDisabled">
        {{ getActionText() }}
      </el-button>
      <el-button
          v-if="orderInfo.status <= 1"
          type="danger"
          @click="handleCancel"
      >
        取消订单
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { orderApi, orderItemApi } from '@/api'

const props = defineProps({
  orderId: {
    type: Number,
    required: true
  }
})

const loading = ref(true)
const orderInfo = ref({})
const orderItems = ref([])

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

const getActionText = () => {
  const texts = {
    0: '确认支付',
    1: '确认发货',
    2: '确认收货'
  }
  return texts[orderInfo.value.status] || '完成订单'
}

const isActionDisabled = () => {
  return orderInfo.value.status >= 3
}

const handleAction = async () => {
  try {
    const nextStatus = orderInfo.value.status + 1
    const response = await orderApi.updateStatus(props.orderId, nextStatus)
    if (response.data?.success) {
      orderInfo.value.status = nextStatus
      ElMessage.success('操作成功')
    } else {
      ElMessage.error(response.data?.message || '操作失败')
    }
  } catch (error) {
    ElMessage.error('操作失败: ' + error.message)
  }
}

const handleCancel = async () => {
  try {
    const response = await orderApi.updateStatus(props.orderId, 4)
    if (response.data?.success) {
      orderInfo.value.status = 4
      ElMessage.success('订单已取消')
    } else {
      ElMessage.error(response.data?.message || '取消失败')
    }
  } catch (error) {
    ElMessage.error('取消失败: ' + error.message)
  }
}

const loadOrderDetail = async () => {
  loading.value = true
  try {
    // 加载订单信息
    const orderResponse = await orderApi.getById(props.orderId)
    if (orderResponse.data) {
      orderInfo.value = orderResponse.data
    }

    // 加载订单项
    const itemsResponse = await orderItemApi.getByOrderId(props.orderId)
    if (itemsResponse.data) {
      orderItems.value = itemsResponse.data
    }
  } catch (error) {
    // 使用模拟数据
    orderInfo.value = {
      id: props.orderId,
      orderNo: '202312270001',
      user: { username: '张三' },
      totalAmount: 1299.00,
      status: 1,
      createdAt: '2023-12-27 10:30:25',
      updatedAt: '2023-12-27 10:30:25'
    }

    orderItems.value = [
      {
        id: 1,
        productName: 'iPhone 15 Pro',
        quantity: 1,
        price: 8999.00
      },
      {
        id: 2,
        productName: 'AirPods Pro',
        quantity: 1,
        price: 1899.00
      }
    ]

    ElMessage.error('加载失败: ' + error.message)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadOrderDetail()
})
</script>

<style scoped lang="scss">
.order-detail {
  .order-items-section {
    margin-top: 24px;

    h3 {
      margin: 0 0 16px;
      font-size: 18px;
      color: var(--text-primary);
    }
  }

  .order-actions {
    margin-top: 24px;
    display: flex;
    gap: 12px;
  }
}
</style>