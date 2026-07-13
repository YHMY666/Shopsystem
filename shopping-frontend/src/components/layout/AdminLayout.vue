<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside width="200px" class="layout-sidebar">
      <div class="sidebar-header">
        <h2>Shopping Admin</h2>
      </div>
      <el-menu
          :default-active="$route.path"
          router
          class="sidebar-menu"
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409eff"
      >
<!--        <el-menu-item index="/admin/dashboard">-->
<!--          <el-icon><DataBoard /></el-icon>-->
<!--          <span>仪表板</span>-->
<!--        </el-menu-item>-->
        <el-menu-item index="/admin/users">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/products">
          <el-icon><Goods /></el-icon>
          <span>商品管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/orders">
          <el-icon><Document /></el-icon>
          <span>订单管理</span>
        </el-menu-item>
<!--        <el-menu-item index="/admin/statistics">-->
<!--          <el-icon><PieChart /></el-icon>-->
<!--          <span>数据统计</span>-->
<!--        </el-menu-item>-->
      </el-menu>
    </el-aside>

    <el-container>
      <!-- 头部 -->
      <el-header class="layout-header">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/admin/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentRouteName }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" :src="userAvatar" />
              <span class="username">{{ username }}</span>
              <el-icon><arrow-down /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 主内容区 -->
      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import {
  // DataBoard,
  User,
  Goods,
  Document,
  // PieChart,
  ArrowDown
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const currentRouteName = computed(() => {
  const routeMeta = route.meta
  return routeMeta.title || route.name || '页面'
})

const username = computed(() => authStore.user?.username || '管理员')
const userAvatar = computed(() => 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png')

const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      // 跳转到个人中心
      break
    case 'logout':
      authStore.logout()
      router.push('/login')
      break
  }
}
</script>

<style scoped lang="scss">
.layout-container {
  height: 100vh;

  .layout-sidebar {
    background-color: #304156;
    color: white;

    .sidebar-header {
      height: 60px;
      display: flex;
      align-items: center;
      justify-content: center;
      border-bottom: 1px solid #2d3a4b;

      h2 {
        margin: 0;
        font-size: 18px;
        color: white;
      }
    }

    .sidebar-menu {
      border-right: none;
      height: calc(100vh - 60px);
    }
  }

  .layout-header {
    background: white;
    border-bottom: 1px solid #e6e6e6;
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 20px;

    .header-left {
      .el-breadcrumb {
        font-size: 14px;
      }
    }

    .header-right {
      .user-info {
        display: flex;
        align-items: center;
        cursor: pointer;

        .username {
          margin: 0 8px;
          font-size: 14px;
        }
      }
    }
  }

  .layout-main {
    padding: 20px;
    background-color: #f5f7fa;
    overflow-y: auto;
  }
}
</style>