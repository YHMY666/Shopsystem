<template>
  <div class="forbidden">
    <div class="content">
      <h1>403</h1>
      <p>没有权限访问此页面</p>
      <el-button type="primary" @click="$router.push('/')">返回首页</el-button>
    </div>
  </div>
</template>

<script setup>
</script>

<style scoped lang="scss">
.forbidden {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #e6a23c 0%, #f56c6c 100%);

  .content {
    text-align: center;
    background: white;
    padding: 40px;
    border-radius: 10px;
    box-shadow: 0 15px 35px rgba(0, 0, 0, 0.1);

    h1 {
      font-size: 100px;
      color: #e6a23c;
      margin: 0;
    }

    p {
      font-size: 20px;
      color: #666;
      margin: 20px 0 30px;
    }
  }
}
</style>