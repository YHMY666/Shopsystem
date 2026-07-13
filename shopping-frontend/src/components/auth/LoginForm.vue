<template>
  <el-form
      ref="formRef"
      :model="formData"
      :rules="rules"
      class="login-form"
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

    <el-form-item prop="password">
      <el-input
          v-model="formData.password"
          type="password"
          placeholder="请输入密码"
          :prefix-icon="Lock"
          size="large"
          show-password
          clearable
          @keyup.enter="handleSubmit"
      />
    </el-form-item>

    <el-form-item>
      <el-button
          type="primary"
          size="large"
          :loading="loading"
          @click="handleSubmit"
          class="submit-btn"
      >
        登录
      </el-button>
    </el-form-item>

    <div class="form-links">
      <router-link to="/register" class="link">立即注册</router-link>
      <span class="divider">|</span>
      <a href="#" class="link" @click.prevent="$emit('forgot-password')">忘记密码</a>
    </div>
  </el-form>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { User, Lock } from '@element-plus/icons-vue'

const emit = defineEmits(['submit', 'forgot-password'])

const formRef = ref()
const loading = ref(false)

const formData = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    const valid = await formRef.value.validate()
    if (valid) {
      loading.value = true
      await emit('submit', formData)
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
.login-form {
  .submit-btn {
    width: 100%;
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

    .divider {
      margin: 0 10px;
      color: var(--border-color);
    }
  }
}
</style>