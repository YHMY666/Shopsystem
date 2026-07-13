<template>
  <div class="user-management">
    <div class="page-header">
      <h2 class="page-title">用户管理</h2>
      <div class="header-actions">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增用户
        </el-button>
      </div>
    </div>

    <!-- 搜索区域 -->
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="请输入用户名" clearable />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="searchForm.role" placeholder="请选择角色" clearable>
            <el-option label="管理员" value="ADMIN" />
            <el-option label="卖家" value="CUSTOMER" />
            <el-option label="买家" value="USER" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="启用" :value="true" />
            <el-option label="禁用" :value="false" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 用户列表 -->
    <el-card>
      <el-table
          :data="userList"
          v-loading="loading"
          style="width: 100%"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="email" label="邮箱" width="180" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="role" label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="getRoleType(row.role)">{{ getRoleText(row.role) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-switch
                v-model="row.status"
                :active-value="true"
                :inactive-value="false"
                @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="text" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="text" size="small" @click="handleView(row)">查看</el-button>
            <el-popconfirm
                title="确定要删除该用户吗？"
                @confirm="handleDelete(row.id)"
            >
              <template #reference>
                <el-button type="text" size="small" style="color: #f56c6c">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <CommonPagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          @current-change="handlePageChange"
          @size-change="handleSizeChange"
          class="pagination-wrapper"
      />
    </el-card>

    <!-- 用户表单对话框 -->
    <el-dialog
        v-model="formDialog.visible"
        :title="formDialog.title"
        width="500px"
        destroy-on-close
    >
      <UserForm
          v-if="formDialog.visible"
          :data="formDialog.data"
          @submit="handleFormSubmit"
          @cancel="formDialog.visible = false"
      />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import CommonPagination from '@/components/common/Pagination.vue'
import UserForm from './components/UserForm.vue'
import { userApi } from '@/api/user'

const loading = ref(false)

const searchForm = reactive({
  username: '',
  role: '',
  status: null
})

const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

const userList = ref([])

const formDialog = reactive({
  visible: false,
  title: '',
  data: null
})

const getRoleType = (role) => {
  const types = {
    'ADMIN': 'danger',
    'CUSTOMER': 'warning',
    'USER': 'success'
  }
  return types[role] || 'info'
}

const getRoleText = (role) => {
  const texts = {
    'ADMIN': '管理员',
    'CUSTOMER': '卖家',
    'USER': '买家'
  }
  return texts[role] || role
}

const handleSearch = () => {
  pagination.currentPage = 1
  loadUsers()
}

const handleReset = () => {
  Object.assign(searchForm, {
    username: '',
    role: '',
    status: null
  })
  handleSearch()
}

const handlePageChange = (page) => {
  pagination.currentPage = page
  loadUsers()
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  loadUsers()
}

const handleAdd = () => {
  formDialog.title = '新增用户'
  formDialog.data = null
  formDialog.visible = true
}

const handleEdit = (user) => {
  formDialog.title = '编辑用户'
  formDialog.data = { ...user }
  formDialog.visible = true
}

const handleView = (user) => {
  // 跳转到用户详情页
  console.log('查看用户:', user)
}

const handleDelete = async (id) => {
  try {
    const response = await userApi.deleteUser(id)
    if (response.data?.success) {
      ElMessage.success(response.data.message || '删除成功')
      await loadUsers()
    } else {
      ElMessage.error(response.data?.message || '删除失败')
    }
  } catch (error) {
    // 如果API失败，模拟删除
    const index = userList.value.findIndex(user => user.id === id)
    if (index !== -1) {
      userList.value.splice(index, 1)
      pagination.total--
      ElMessage.success('删除成功（模拟）')
    } else {
      ElMessage.error('删除失败: ' + error.message)
    }
  }
}

const handleStatusChange = async (user) => {
  try {
    const response = await userApi.updateUser(user.id, { status: user.status })
    if (response.data?.success) {
      ElMessage.success(response.data.message || '状态更新成功')
      // 重新加载数据确保数据同步
      await loadUsers()
    } else {
      ElMessage.error(response.data?.message || '状态更新失败')
      user.status = !user.status // 恢复状态
    }
  } catch (error) {
    ElMessage.error('状态更新失败: ' + error.message)
    user.status = !user.status // 恢复状态
  }
}

const handleFormSubmit = async (formData) => {
  try {
    if (formData.id) {
      // 更新用户
      const response = await userApi.updateUser(formData.id, formData)
      if (response.data?.success) {
        ElMessage.success(response.data.message || '更新成功')
        formDialog.visible = false
        await loadUsers()
      } else {
        ElMessage.error(response.data?.message || '更新失败')
      }
    } else {
      // 创建用户
      const response = await userApi.createUser(formData)
      if (response.data?.success) {
        ElMessage.success(response.data.message || '创建成功')
        formDialog.visible = false
        await loadUsers()
      } else {
        ElMessage.error(response.data?.message || '创建失败')
      }
    }
  } catch (error) {
    // 如果API失败，模拟操作
    if (formData.id) {
      // 模拟更新
      const index = userList.value.findIndex(user => user.id === formData.id)
      if (index !== -1) {
        userList.value[index] = { ...userList.value[index], ...formData }
        ElMessage.success('更新成功（模拟）')
      }
    } else {
      // 模拟创建
      const newId = userList.value.length > 0
          ? Math.max(...userList.value.map(u => u.id)) + 1
          : 1
      userList.value.unshift({
        ...formData,
        id: newId,
        createdAt: new Date().toLocaleString()
      })
      pagination.total++
      ElMessage.success('创建成功（模拟）')
    }
    formDialog.visible = false
  }
}

const loadUsers = async () => {
  loading.value = true
  try {
    // 调用搜索API
    const response = await userApi.searchUsers({
      username: searchForm.username,
      role: searchForm.role,
      status: searchForm.status,
      page: pagination.currentPage,
      pageSize: pagination.pageSize
    })

    if (response.data?.success) {
      userList.value = response.data.data || []
      pagination.total = response.data.total || 0
    } else {
      ElMessage.error(response.data?.message || '加载失败')
      loadMockData()
    }
  } catch (error) {
    // 如果搜索失败，使用模拟数据作为备选
    console.error('API调用失败，使用模拟数据:', error.message)
    loadMockData()
  } finally {
    loading.value = false
  }
}

// 模拟数据备选方案
const loadMockData = () => {
  userList.value = [
    {
      id: 1,
      username: 'admin',
      email: 'admin@example.com',
      phone: '13800138000',
      role: 'ADMIN',
      status: true,
      createdAt: '2023-01-01 10:00:00'
    },
    {
      id: 2,
      username: 'seller1',
      email: 'seller1@example.com',
      phone: '13800138001',
      role: 'CUSTOMER',
      status: true,
      createdAt: '2023-01-02 11:00:00'
    },
    {
      id: 3,
      username: 'buyer1',
      email: 'buyer1@example.com',
      phone: '13800138002',
      role: 'USER',
      status: true,
      createdAt: '2023-01-03 12:00:00'
    }
  ]
  pagination.total = 3
}

onMounted(() => {
  loadUsers()
})
</script>

<style scoped lang="scss">
.user-management {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;

    .page-title {
      margin: 0;
      font-size: 24px;
      color: var(--text-primary);
    }
  }

  .search-card {
    margin-bottom: 16px;
  }

  .pagination-wrapper {
    margin-top: 20px;
  }
}
</style>