<template>
  <div class="admin-dashboard">
    <h2 class="page-title">管理员仪表板</h2>

    <!-- 统计卡片 -->
    <div class="stats-cards">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="6" v-for="stat in stats" :key="stat.title">
          <el-card class="stat-card" shadow="hover">
            <div class="stat-content">
              <div class="stat-icon" :style="{ backgroundColor: stat.color }">
                <el-icon :size="24"><component :is="stat.icon" /></el-icon>
              </div>
              <div class="stat-info">
                <h3 class="stat-title">{{ stat.title }}</h3>
                <p class="stat-value">{{ stat.value }}</p>
                <div class="stat-trend">
                  <span :class="stat.trendClass">{{ stat.trend }}</span>
                  对比昨天
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 图表区域 -->
    <div class="charts-section">
      <el-row :gutter="20">
        <el-col :xs="24" :md="16">
          <el-card class="chart-card" shadow="never">
            <template #header>
              <div class="chart-header">
                <h3>销售额趋势</h3>
                <el-select v-model="salesPeriod" size="small" style="width: 120px">
                  <el-option label="近7天" value="7days" />
                  <el-option label="近30天" value="30days" />
                  <el-option label="近一年" value="1year" />
                </el-select>
              </div>
            </template>
            <div class="chart-container">
              <!-- 这里可以集成ECharts或Chart.js -->
              <div class="placeholder-chart">
                <el-empty description="图表组件待集成" />
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :md="8">
          <el-card class="chart-card" shadow="never">
            <template #header>
              <h3>用户分布</h3>
            </template>
            <div class="chart-container">
              <div class="placeholder-chart">
                <el-empty description="图表组件待集成" />
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 最近订单 -->
    <div class="recent-orders">
      <el-card shadow="never">
        <template #header>
          <div class="orders-header">
            <h3>最近订单</h3>
            <router-link to="/admin/orders" class="view-all">查看全部</router-link>
          </div>
        </template>
        <el-table :data="recentOrders" style="width: 100%" v-loading="loading">
          <el-table-column prop="orderNo" label="订单号" width="180" />
          <el-table-column prop="user" label="用户" width="120" />
          <el-table-column prop="amount" label="金额" width="120">
            <template #default="{ row }">
              ¥{{ row.amount }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="120">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="下单时间" width="180" />
          <el-table-column label="操作" width="100" fixed="right">
            <template #default="{ row }">
              <el-button type="text" size="small" @click="viewOrder(row.id)">查看</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  User,
  ShoppingCart,
  Money,
  Goods
} from '@element-plus/icons-vue'

const router = useRouter()
const loading = ref(false)
const salesPeriod = ref('7days')

const stats = ref([
  {
    title: '总用户数',
    value: '1,234',
    icon: User,
    color: '#409eff',
    trend: '+12%',
    trendClass: 'trend-up'
  },
  {
    title: '商品总数',
    value: '567',
    icon: Goods,
    color: '#67c23a',
    trend: '+5%',
    trendClass: 'trend-up'
  },
  {
    title: '今日订单',
    value: '89',
    icon: ShoppingCart,
    color: '#e6a23c',
    trend: '-2%',
    trendClass: 'trend-down'
  },
  {
    title: '今日销售额',
    value: '¥12,345',
    icon: Money,
    color: '#f56c6c',
    trend: '+8%',
    trendClass: 'trend-up'
  }
])

const recentOrders = ref([
  {
    id: 1,
    orderNo: '202312270001',
    user: '张三',
    amount: 1299.00,
    status: 1,
    createdAt: '2023-12-27 10:30:25'
  },
  {
    id: 2,
    orderNo: '202312270002',
    user: '李四',
    amount: 459.00,
    status: 2,
    createdAt: '2023-12-27 09:15:10'
  },
  {
    id: 3,
    orderNo: '202312270003',
    user: '王五',
    amount: 2999.00,
    status: 0,
    createdAt: '2023-12-27 08:45:30'
  },
  {
    id: 4,
    orderNo: '202312270004',
    user: '赵六',
    amount: 899.00,
    status: 3,
    createdAt: '2023-12-27 14:20:15'
  }
])

const getStatusType = (status) => {
  const types = ['info', 'primary', 'success', 'warning', 'danger']
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = ['待支付', '已支付', '已发货', '已完成', '已取消']
  return texts[status] || '未知'
}

const viewOrder = (id) => {
  router.push(`/admin/orders/${id}`)
}

onMounted(() => {
  // 可以在这里加载真实数据
  loadDashboardData()
})

const loadDashboardData = async () => {
  loading.value = true
  try {
    // 这里调用API加载数据
    // const response = await dashboardApi.getStats()
    // stats.value = response.data.stats
    // recentOrders.value = response.data.recentOrders
  } catch (error) {
    console.error('加载仪表板数据失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="scss">
.admin-dashboard {
  .page-title {
    margin: 0 0 24px;
    font-size: 24px;
    color: var(--text-primary);
  }

  .stats-cards {
    margin-bottom: 24px;

    .stat-card {
      .stat-content {
        display: flex;
        align-items: center;

        .stat-icon {
          width: 50px;
          height: 50px;
          border-radius: 10px;
          display: flex;
          align-items: center;
          justify-content: center;
          color: white;
          margin-right: 16px;
          flex-shrink: 0;
        }

        .stat-info {
          flex: 1;

          .stat-title {
            margin: 0 0 8px;
            font-size: 14px;
            color: var(--text-secondary);
          }

          .stat-value {
            margin: 0 0 4px;
            font-size: 24px;
            font-weight: bold;
            color: var(--text-primary);
          }

          .stat-trend {
            font-size: 12px;
            color: var(--text-secondary);

            .trend-up {
              color: var(--success-color);
            }

            .trend-down {
              color: var(--danger-color);
            }
          }
        }
      }
    }
  }

  .charts-section {
    margin-bottom: 24px;

    .chart-card {
      height: 100%;

      .chart-header {
        display: flex;
        justify-content: space-between;
        align-items: center;

        h3 {
          margin: 0;
          font-size: 16px;
        }
      }

      .chart-container {
        height: 300px;

        .placeholder-chart {
          height: 100%;
          display: flex;
          align-items: center;
          justify-content: center;
        }
      }
    }
  }

  .recent-orders {
    .orders-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      h3 {
        margin: 0;
        font-size: 16px;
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
}
</style>