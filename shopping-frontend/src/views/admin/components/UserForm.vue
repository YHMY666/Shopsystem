<template>
  <el-form
      ref="formRef"
      :model="formData"
      :rules="rules"
      label-width="100px"
  >
    <el-form-item label="用户名" prop="username">
      <el-input v-model="formData.username" placeholder="请输入用户名" />
    </el-form-item>

    <el-form-item label="邮箱" prop="email">
      <el-input v-model="formData.email" placeholder="请输入邮箱" />
    </el-form-item>

    <el-form-item label="手机号" prop="phone">
      <el-input v-model="formData.phone" placeholder="请输入手机号" />
    </el-form-item>

    <el-form-item label="角色" prop="role">
      <el-select v-model="formData.role" placeholder="请选择角色" style="width: 100%">
        <el-option label="管理员" value="ADMIN" />
        <el-option label="卖家" value="CUSTOMER" />
        <el-option label="买家" value="USER" />
      </el-select>
    </el-form-item>

    <el-form-item label="状态" prop="status">
      <el-switch
          v-model="formData.status"
          :active-value="true"
          :inactive-value="false"
      />
    </el-form-item>

    <el-form-item v-if="!formData.id" label="密码" prop="password">
      <el-input
          v-model="formData.password"
          type="password"
          placeholder="请输入密码"
          show-password
      />
    </el-form-item>

    <el-form-item>
      <div class="form-actions">
        <el-button @click="$emit('cancel')">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="loading">确定</el-button>
      </div>
    </el-form-item>
  </el-form>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import { ElMessage } from 'element-plus'

const emit = defineEmits(['submit', 'cancel'])

const props = defineProps({
  data: {
    type: Object,
    default: null
  }
})

const formRef = ref()
const loading = ref(false)

const formData = reactive({
  id: null,
  username: '',
  email: '',
  phone: '',
  role: 'USER',
  status: true,
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在3-20个字符之间', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号格式', trigger: 'blur' }
  ],
  role: [
    { required: true, message: '请选择角色', trigger: 'change' }
  ],
  password: [
    { required: !props.data, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能小于6位', trigger: 'blur' }
  ]
}

// 当传入数据时，初始化表单
watch(() => props.data, (newData) => {
  if (newData) {
    Object.keys(formData).forEach(key => {
      if (newData[key] !== undefined) {
        formData[key] = newData[key]
      }
    })
  } else {
    // 重置表单
    Object.assign(formData, {
      id: null,
      username: '',
      email: '',
      phone: '',
      role: 'USER',
      status: true,
      password: ''
    })
  }
}, { immediate: true })

const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    const valid = await formRef.value.validate()
    if (valid) {
      loading.value = true
      // 如果是更新，不需要发送密码
      if (formData.id && !formData.password) {
        const { password, ...dataToSubmit } = formData
        emit('submit', dataToSubmit)
      } else {
        emit('submit', formData)
      }
    }
  } catch (error) {
    console.error('表单验证失败:', error)
  } finally {
    loading.value = false
  }
}

// 暴露方法供父组件调用
defineExpose({
  resetForm: () => {
    formRef.value?.resetFields()
  },
  setLoading: (value) => {
    loading.value = value
  }
})
</script>

<style scoped lang="scss">
.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>