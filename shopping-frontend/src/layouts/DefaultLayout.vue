<template>
  <div class="default-layout">
    <header v-if="showHeader" class="layout-header">
      <slot name="header">
        <CommonHeader :title="title" />
      </slot>
    </header>

    <div class="layout-body">
      <aside v-if="showSidebar" class="layout-sidebar">
        <slot name="sidebar">
          <CommonSidebar :title="sidebarTitle" />
        </slot>
      </aside>

      <main class="layout-main">
        <slot name="default"></slot>
      </main>
    </div>

    <footer v-if="showFooter" class="layout-footer">
      <slot name="footer">
        <CommonFooter />
      </slot>
    </footer>
  </div>
</template>

<script setup>
import CommonHeader from '@/components/common/Header.vue'
import CommonSidebar from '@/components/common/Sidebar.vue'
import CommonFooter from '@/components/common/Footer.vue'

defineProps({
  title: {
    type: String,
    default: 'Shopping System'
  },
  sidebarTitle: {
    type: String,
    default: '导航菜单'
  },
  showHeader: {
    type: Boolean,
    default: true
  },
  showSidebar: {
    type: Boolean,
    default: false
  },
  showFooter: {
    type: Boolean,
    default: true
  }
})
</script>

<style scoped lang="scss">
.default-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;

  .layout-header {
    flex-shrink: 0;
  }

  .layout-body {
    flex: 1;
    display: flex;
    min-height: 0;

    .layout-sidebar {
      flex-shrink: 0;
      width: 200px;
      border-right: 1px solid var(--border-color);
      background: var(--background-color);
    }

    .layout-main {
      flex: 1;
      padding: 20px;
      overflow-y: auto;
      background: white;
    }
  }

  .layout-footer {
    flex-shrink: 0;
  }
}
</style>