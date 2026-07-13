<template>
  <div class="login-container">
    <div class="login-box">
      <h2 class="title">购物管理系统</h2>
      <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="loginRules"
          class="login-form"
      >
        <el-form-item prop="username">
          <el-input
              v-model="loginForm.username"
              placeholder="请输入用户名"
              prefix-icon="User"
              size="large"
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入密码"
              prefix-icon="Lock"
              size="large"
              show-password
          />
        </el-form-item>

        <el-form-item>
          <el-button
              type="primary"
              size="large"
              :loading="loading"
              @click="handleLogin"
              class="login-btn"
          >
            登录
          </el-button>
        </el-form-item>

        <div class="register-link">
          没有账号？
          <router-link to="/register">立即注册</router-link>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { formRules } from '@/utils/validation'

const router = useRouter()
const authStore = useAuthStore()

const loginFormRef = ref()
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const loginRules = {
  username: [formRules.required('请输入用户名')],
  password: [formRules.required('请输入密码')]
}

const handleLogin = async () => {

  if (!loginFormRef.value) return


  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await authStore.login(loginForm)
        ElMessage.success('登录成功')

        // 根据角色跳转到不同的页面
        const userRole = authStore.user?.role
        console.log('用户角色:', userRole)  // 添加日志

        let targetRoute = '/'
        switch (userRole) {
          case 'ADMIN':
            targetRoute = '/admin'
            break
          case 'CUSTOMER':
            targetRoute = '/customer/dashboard'
            break
          case 'USER':
            targetRoute = '/user/home'
            break
          default:
            targetRoute = '/'
        }

        console.log('跳转到:', targetRoute)
        await router.push(targetRoute)

      } catch (error) {
        console.error('登录错误:', error)
        ElMessage.error(error.message || '登录失败')
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped lang="scss">
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);

  .login-box {
    width: 400px;
    padding: 40px;
    background: white;
    border-radius: 10px;
    box-shadow: 0 15px 35px rgba(0, 0, 0, 0.1);

    .title {
      text-align: center;
      margin-bottom: 30px;
      color: #333;
      font-size: 24px;
    }

    .login-form {
      .login-btn {
        width: 100%;
      }

      .register-link {
        text-align: center;
        margin-top: 20px;
        color: #666;

        a {
          color: #409eff;
          text-decoration: none;

          &:hover {
            text-decoration: underline;
          }
        }
      }
    }
  }
}
</style>