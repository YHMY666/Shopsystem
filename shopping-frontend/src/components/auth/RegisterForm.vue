<template>
  <el-form
      ref="formRef"
      :model="formData"
      :rules="rules"
      class="register-form"
  >
    <el-form-item prop="username">
      <el-input
          v-model="formData.username"
          placeholder="请输入用户名"
          :prefix-icon="User"
          size="large"
          clearable
      />
    </el-form-item>

    <el-form-item prop="email">
      <el-input
          v-model="formData.email"
          placeholder="请输入邮箱"
          :prefix-icon="Message"
          size="large"
          clearable
      />
    </el-form-item>

    <el-form-item prop="phone">
      <el-input
          v-model="formData.phone"
          placeholder="请输入手机号"
          :prefix-icon="Phone"
          size="large"
          clearable
      />
    </el-form-item>

    <el-form-item prop="password">
      <el-input
          v-model="formData.password"
          type="password"
          placeholder="请输入密码"
          :prefix-icon="Lock"
          size="large"
          show-password
          clearable
      />
    </el-form-item>

    <el-form-item prop="confirmPassword">
      <el-input
          v-model="formData.confirmPassword"
          type="password"
          placeholder="请确认密码"
          :prefix-icon="Lock"
          size="large"
          show-password
          clearable
      />
    </el-form-item>

    <!-- 修改：移除角色选择，固定显示为买家 -->
    <el-form-item>
      <div class="role-display">
        <span class="role-label">注册角色：</span>
        <span class="role-value">买家</span>
      </div>
      <!-- 隐藏字段，固定为USER -->
      <input type="hidden" v-model="formData.role" />
    </el-form-item>

    <el-form-item>
      <el-button
          type="primary"
          size="large"
          :loading="loading"
          @click="handleSubmit"
          class="submit-btn"
      >
        注册
      </el-button>
    </el-form-item>

    <div class="form-links">
      <router-link to="/login" class="link">已有账号？立即登录</router-link>
    </div>
  </el-form>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { User, Message, Phone, Lock } from '@element-plus/icons-vue'

const emit = defineEmits(['submit'])

const formRef = ref()
const loading = ref(false)

const formData = reactive({
  username: '',
  email: '',
  phone: '',
  password: '',
  confirmPassword: '',
  role: 'USER' // 固定为买家
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请确认密码'))
  } else if (value !== formData.password) {
    callback(new Error('两次输入密码不一致'))
  } else {
    callback()
  }
}

// 修改：移除role的验证规则，因为现在是固定的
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
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能小于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    const valid = await formRef.value.validate()
    if (valid) {
      loading.value = true

      // 确保提交的数据中role为USER
      const submitData = {
        ...formData,
        role: 'USER' // 强制设置为买家
      }

      await emit('submit', submitData)
    }
  } catch (error) {
    console.error('表单验证失败:', error)
  } finally {
    loading.value = false
  }
}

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
.register-form {
  .submit-btn {
    width: 100%;
  }

  .role-display {
    padding: 8px 0;
    .role-label {
      color: #666;
      margin-right: 8px;
    }
    .role-value {
      color: #409eff;
      font-weight: 500;
    }
  }

  .form-links {
    text-align: center;
    margin-top: 20px;

    .link {
      color: var(--primary-color);
      text-decoration: none;
      font-size: 14px;

      &:hover {
        text-decoration: underline;
      }
    }
  }
}
</style>