<template>
  <aside class="common-sidebar">
    <div class="sidebar-header">
      <slot name="header">
        <h3>{{ title }}</h3>
      </slot>
    </div>
    <div class="sidebar-content">
      <slot></slot>
    </div>
    <div class="sidebar-footer">
      <slot name="footer"></slot>
    </div>
  </aside>
</template>

<script setup>
defineProps({
  title: {
    type: String,
    default: '导航菜单'
  },
  width: {
    type: String,
    default: '200px'
  }
})
</script>

<style scoped lang="scss">
.common-sidebar {
  width: v-bind(width);
  background-color: var(--background-color);
  border-right: 1px solid var(--border-color);
  height: 100%;
  display: flex;
  flex-direction: column;

  .sidebar-header {
    padding: 20px;
    border-bottom: 1px solid var(--border-color);

    h3 {
      margin: 0;
      color: var(--text-primary);
      font-size: 16px;
      font-weight: 600;
    }
  }

  .sidebar-content {
    flex: 1;
    overflow-y: auto;
    padding: 10px 0;
  }

  .sidebar-footer {
    padding: 15px;
    border-top: 1px solid var(--border-color);
    text-align: center;
  }
}
</style>