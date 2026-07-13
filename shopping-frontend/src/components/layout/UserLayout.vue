<template>
  <el-container class="layout-container">
    <!-- 头部 -->
    <el-header class="layout-header">
      <div class="header-left">
        <router-link to="/user/home" class="logo">
          <h1>Shopping Mall</h1>
        </router-link>
        <el-menu
            :default-active="$route.path"
            mode="horizontal"
            router
            class="header-menu"
        >
          <el-menu-item index="/user/home">首页</el-menu-item>
          <el-menu-item index="/user/products">商品浏览</el-menu-item>
          <el-menu-item index="/user/cart">购物车</el-menu-item>
          <el-menu-item index="/user/orders">我的订单</el-menu-item>
        </el-menu>
      </div>
      <div class="header-right">
        <div class="cart-info" @click="$router.push('/user/cart')">
          <el-icon><ShoppingCart /></el-icon>
          <span class="cart-count" v-if="cartTotalQuantity > 0">{{ cartTotalQuantity }}</span>
          购物车
        </div>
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

    <!-- 底部 -->
    <el-footer class="layout-footer">
      <div class="footer-content">
        <p>&copy; 2023 Shopping Mall. All rights reserved.</p>
        <p>联系我们: service@shopping.com | 客服电话: 400-123-4567</p>
      </div>
    </el-footer>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useCartStore } from '@/stores/cart'
import {
  ShoppingCart,
  ArrowDown
} from '@element-plus/icons-vue'

const router = useRouter()
const authStore = useAuthStore()
const cartStore = useCartStore()

const username = computed(() => authStore.user?.username || '用户')
const userAvatar = computed(() => 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png')
const cartTotalQuantity = computed(() => cartStore.totalQuantity)

const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      router.push('/user/profile')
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
  min-height: 100vh;

  .layout-header {
    background: white;
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 40px;
    z-index: 1000;

    .header-left {
      display: flex;
      align-items: center;

      .logo {
        text-decoration: none;

        h1 {
          margin: 0;
          font-size: 24px;
          color: var(--primary-color);
        }
      }

      .header-menu {
        margin-left: 40px;
        border-bottom: none;
      }
    }

    .header-right {
      display: flex;
      align-items: center;

      .cart-info {
        display: flex;
        align-items: center;
        margin-right: 30px;
        cursor: pointer;
        padding: 8px 16px;
        border-radius: 4px;
        transition: background-color 0.3s;

        &:hover {
          background-color: var(--background-color);
        }

        .el-icon {
          margin-right: 8px;
          font-size: 18px;
        }

        .cart-count {
          background-color: var(--danger-color);
          color: white;
          border-radius: 50%;
          width: 20px;
          height: 20px;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 12px;
          margin-right: 8px;
        }
      }

      .user-info {
        display: flex;
        align-items: center;
        cursor: pointer;
        padding: 8px 16px;
        border-radius: 4px;
        transition: background-color 0.3s;

        &:hover {
          background-color: var(--background-color);
        }

        .username {
          margin: 0 8px;
          font-size: 14px;
        }
      }
    }
  }

  .layout-main {
    padding: 20px 40px;
    min-height: calc(100vh - 120px);
    background-color: var(--background-color);
  }

  .layout-footer {
    background: #333;
    color: white;
    display: flex;
    align-items: center;
    justify-content: center;
    height: 60px;

    .footer-content {
      text-align: center;

      p {
        margin: 4px 0;
        font-size: 14px;
        color: #ccc;
      }
    }
  }
}
</style>