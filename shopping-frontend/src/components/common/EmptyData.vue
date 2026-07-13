<template>
  <div class="empty-container">
    <div class="empty-content">
      <div class="empty-icon">
        <slot name="icon">
          <el-icon :size="iconSize"><component :is="icon" /></el-icon>
        </slot>
      </div>
      <p class="empty-text">{{ text }}</p>
      <div class="empty-action" v-if="showAction">
        <slot name="action">
          <el-button type="primary" @click="$emit('action')">{{ actionText }}</el-button>
        </slot>
      </div>
    </div>
  </div>
</template>

<script setup>
import { Document } from '@element-plus/icons-vue'

defineProps({
  text: {
    type: String,
    default: '暂无数据'
  },
  icon: {
    type: [String, Object],
    default: Document
  },
  iconSize: {
    type: Number,
    default: 48
  },
  showAction: {
    type: Boolean,
    default: false
  },
  actionText: {
    type: String,
    default: '刷新'
  }
})

defineEmits(['action'])
</script>

<style scoped lang="scss">
.empty-container {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  text-align: center;

  .empty-content {
    .empty-icon {
      margin-bottom: 20px;
      color: var(--text-placeholder);
    }

    .empty-text {
      margin: 0 0 24px;
      color: var(--text-secondary);
      font-size: 16px;
    }

    .empty-action {
      .el-button {
        min-width: 120px;
      }
    }
  }
}
</style>