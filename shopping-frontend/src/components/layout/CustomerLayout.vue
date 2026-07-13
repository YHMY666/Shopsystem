<!--<template>-->
<!--  <el-container class="layout-container">-->
<!--    &lt;!&ndash; 侧边栏 &ndash;&gt;-->
<!--    <el-aside width="200px" class="layout-sidebar">-->
<!--      <div class="sidebar-header">-->
<!--        <h2>卖家中心</h2>-->
<!--      </div>-->
<!--      <el-menu-->
<!--          :default-active="$route.path"-->
<!--          router-->
<!--          class="sidebar-menu"-->
<!--          background-color="#2c3e50"-->
<!--          text-color="#ecf0f1"-->
<!--          active-text-color="#3498db"-->
<!--      >-->
<!--        <el-menu-item index="/customer/dashboard">-->
<!--          <el-icon><DataBoard /></el-icon>-->
<!--          <span>仪表板</span>-->
<!--        </el-menu-item>-->
<!--        <el-menu-item index="/customer/products">-->
<!--          <el-icon><Goods /></el-icon>-->
<!--          <span>我的商品</span>-->
<!--        </el-menu-item>-->
<!--        <el-menu-item index="/customer/orders">-->
<!--          <el-icon><Document /></el-icon>-->
<!--          <span>订单管理</span>-->
<!--        </el-menu-item>-->
<!--        <el-menu-item index="/customer/statistics">-->
<!--          <el-icon><PieChart /></el-icon>-->
<!--          <span>销售统计</span>-->
<!--        </el-menu-item>-->
<!--      </el-menu>-->
<!--    </el-aside>-->

<!--    <el-container>-->
<!--      &lt;!&ndash; 头部 &ndash;&gt;-->
<!--      <el-header class="layout-header">-->
<!--        <div class="header-left">-->
<!--          <el-breadcrumb separator="/">-->
<!--            <el-breadcrumb-item :to="{ path: '/customer/dashboard' }">卖家中心</el-breadcrumb-item>-->
<!--            <el-breadcrumb-item>{{ currentRouteName }}</el-breadcrumb-item>-->
<!--          </el-breadcrumb>-->
<!--        </div>-->
<!--        <div class="header-right">-->
<!--          <el-button type="primary" @click="addProduct" v-if="$route.path.includes('/customer/products')">-->
<!--            <el-icon><Plus /></el-icon>-->
<!--            发布商品-->
<!--          </el-button>-->
<!--          <el-dropdown @command="handleCommand">-->
<!--            <span class="user-info">-->
<!--              <el-avatar :size="32" :src="userAvatar" />-->
<!--              <span class="username">{{ username }}</span>-->
<!--              <el-icon><arrow-down /></el-icon>-->
<!--            </span>-->
<!--            <template #dropdown>-->
<!--              <el-dropdown-menu>-->
<!--                <el-dropdown-item command="logout">退出登录</el-dropdown-item>-->
<!--              </el-dropdown-menu>-->
<!--            </template>-->
<!--          </el-dropdown>-->
<!--        </div>-->
<!--      </el-header>-->

<!--      &lt;!&ndash; 主内容区 &ndash;&gt;-->
<!--      <el-main class="layout-main">-->
<!--        <router-view />-->
<!--      </el-main>-->
<!--    </el-container>-->
<!--  </el-container>-->
<!--</template>-->

<!--<script setup>-->
<!--import { computed } from 'vue'-->
<!--import { useRoute, useRouter } from 'vue-router'-->
<!--import { useAuthStore } from '@/stores/auth'-->
<!--import {-->
<!--  DataBoard,-->
<!--  Goods,-->
<!--  Document,-->
<!--  PieChart,-->
<!--  Plus,-->
<!--  ArrowDown-->
<!--} from '@element-plus/icons-vue'-->

<!--const route = useRoute()-->
<!--const router = useRouter()-->
<!--const authStore = useAuthStore()-->

<!--const currentRouteName = computed(() => {-->
<!--  const routeMeta = route.meta-->
<!--  return routeMeta.title || route.name || '页面'-->
<!--})-->

<!--const username = computed(() => authStore.user?.username || '卖家')-->
<!--const userAvatar = computed(() => 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png')-->

<!--const addProduct = () => {-->
<!--  router.push('/customer/products/edit')-->
<!--}-->

<!--const handleCommand = (command) => {-->
<!--  switch (command) {-->
<!--    case 'logout':-->
<!--      authStore.logout()-->
<!--      router.push('/login')-->
<!--      break-->
<!--  }-->
<!--}-->
<!--</script>-->

<!--<style scoped lang="scss">-->
<!--.layout-container {-->
<!--  height: 100vh;-->

<!--  .layout-sidebar {-->
<!--    background-color: #2c3e50;-->
<!--    color: white;-->

<!--    .sidebar-header {-->
<!--      height: 60px;-->
<!--      display: flex;-->
<!--      align-items: center;-->
<!--      justify-content: center;-->
<!--      border-bottom: 1px solid #34495e;-->

<!--      h2 {-->
<!--        margin: 0;-->
<!--        font-size: 18px;-->
<!--        color: white;-->
<!--      }-->
<!--    }-->

<!--    .sidebar-menu {-->
<!--      border-right: none;-->
<!--      height: calc(100vh - 60px);-->
<!--    }-->
<!--  }-->

<!--  .layout-header {-->
<!--    background: white;-->
<!--    border-bottom: 1px solid #e6e6e6;-->
<!--    display: flex;-->
<!--    align-items: center;-->
<!--    justify-content: space-between;-->
<!--    padding: 0 20px;-->

<!--    .header-left {-->
<!--      .el-breadcrumb {-->
<!--        font-size: 14px;-->
<!--      }-->
<!--    }-->

<!--    .header-right {-->
<!--      display: flex;-->
<!--      align-items: center;-->

<!--      .el-button {-->
<!--        margin-right: 20px;-->
<!--      }-->

<!--      .user-info {-->
<!--        display: flex;-->
<!--        align-items: center;-->
<!--        cursor: pointer;-->
<!--        padding: 8px 16px;-->
<!--        border-radius: 4px;-->
<!--        transition: background-color 0.3s;-->

<!--        &:hover {-->
<!--          background-color: var(&#45;&#45;background-color);-->
<!--        }-->

<!--        .username {-->
<!--          margin: 0 8px;-->
<!--          font-size: 14px;-->
<!--        }-->
<!--      }-->
<!--    }-->
<!--  }-->

<!--  .layout-main {-->
<!--    padding: 20px;-->
<!--    background-color: #f5f7fa;-->
<!--    overflow-y: auto;-->
<!--  }-->
<!--}-->
<!--</style>-->