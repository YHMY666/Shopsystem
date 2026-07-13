<template>
  <el-container class="main-layout">
    <el-header class="main-header">
      <slot name="header">
        <CommonHeader :title="title">
          <template #left>
            <h1 class="logo">{{ title }}</h1>
          </template>
          <template #right>
            <div class="user-info">
              <el-dropdown @command="handleCommand">
                <span class="user-dropdown">
                  <el-avatar :size="32" :src="userAvatar" />
                  <span class="username">{{ username }}</span>
                  <el-icon><arrow-down /></el-icon>
                </span>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="profile">
                      <el-icon><User /></el-icon>
                      个人中心
                    </el-dropdown-item>
                    <el-dropdown-item divided command="logout">
                      <el-icon><SwitchButton /></el-icon>
                      退出登录
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </template>
        </CommonHeader>
      </slot>
    </el-header>

    <el-container class="main-body">
      <el-aside v-if="showSidebar" class="main-sidebar">
        <slot name="sidebar">
          <CommonSidebar :title="sidebarTitle">
            <el-menu
                :default-active="activeMenu"
                router
                class="main-menu"
            >
              <slot name="menu-items">
                <el-menu-item index="/dashboard">
                  <el-icon><DataBoard /></el-icon>
                  <span>仪表板</span>
                </el-menu-item>
              </slot>
            </el-menu>
          </CommonSidebar>
        </slot>
      </el-aside>

      <el-main class="main-content">
        <slot></slot>
      </el-main>
    </el-container>

    <el-footer v-if="showFooter" class="main-footer">
      <slot name="footer">
        <CommonFooter />
      </slot>
    </el-footer>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import {
  User,
  SwitchButton,
  ArrowDown,
  DataBoard
} from '@element-plus/icons-vue'
import CommonHeader from '@/components/common/Header.vue'
import CommonSidebar from '@/components/common/Sidebar.vue'
import CommonFooter from '@/components/common/Footer.vue'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

defineProps({
  title: {
    type: String,
    default: '购物管理系统'
  },
  sidebarTitle: {
    type: String,
    default: '导航菜单'
  },
  showSidebar: {
    type: Boolean,
    default: true
  },
  showFooter: {
    type: Boolean,
    default: true
  }
})

const activeMenu = computed(() => route.path)
const username = computed(() => authStore.user?.username || '用户')
const userAvatar = computed(() => 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png')

const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'logout':
      authStore.logout()
      router.push('/login')
      break
  }
}
</script>

<style scoped lang="scss">
.main-layout {
  min-height: 100vh;

  .main-header {
    padding: 0;
    height: auto;

    .user-info {
      .user-dropdown {
        display: flex;
        align-items: center;
        cursor: pointer;
        padding: 8px 12px;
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

  .main-body {
    min-height: calc(100vh - 60px);
    flex: 1;

    .main-sidebar {
      width: 200px;
      border-right: 1px solid var(--border-color);

      .main-menu {
        border-right: none;
        height: 100%;
      }
    }

    .main-content {
      padding: 20px;
      background-color: var(--background-color);
      overflow-y: auto;
    }
  }

  .main-footer {
    padding: 0;
    height: auto;
  }
}
</style>