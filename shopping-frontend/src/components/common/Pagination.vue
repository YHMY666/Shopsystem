<template>
  <div class="pagination-container">
    <div class="pagination-info" v-if="showInfo">
      共 {{ total }} 条记录，第 {{ currentPage }}/{{ totalPages }} 页
    </div>
    <el-pagination
        v-bind="$attrs"
        :current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        :page-sizes="pageSizes"
        :layout="layout"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        class="pagination"
    />
  </div>
</template>

<script setup>
import { computed } from 'vue'

const emit = defineEmits(['update:currentPage', 'update:pageSize', 'size-change', 'current-change'])

const props = defineProps({
  currentPage: {
    type: Number,
    default: 1
  },
  pageSize: {
    type: Number,
    default: 10
  },
  total: {
    type: Number,
    default: 0
  },
  pageSizes: {
    type: Array,
    default: () => [10, 20, 50, 100]
  },
  layout: {
    type: String,
    default: 'total, sizes, prev, pager, next, jumper'
  },
  showInfo: {
    type: Boolean,
    default: false
  }
})

const totalPages = computed(() => {
  return Math.ceil(props.total / props.pageSize)
})

const handleSizeChange = (size) => {
  emit('update:pageSize', size)
  emit('size-change', size)
}

const handleCurrentChange = (page) => {
  emit('update:currentPage', page)
  emit('current-change', page)
}
</script>

<style scoped lang="scss">
.pagination-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-top: 20px;

  .pagination-info {
    margin-bottom: 10px;
    color: var(--text-secondary);
    font-size: 14px;
  }

  .pagination {
    &.el-pagination {
      justify-content: center;
    }
  }

  @media (max-width: 768px) {
    .pagination {
      :deep(.el-pagination__sizes) {
        display: none;
      }

      :deep(.el-pagination__jump) {
        display: none;
      }
    }
  }
}
</style>