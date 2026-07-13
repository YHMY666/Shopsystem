<template>
  <el-form
      ref="formRef"
      :model="formData"
      :rules="rules"
      label-width="100px"
  >
    <el-form-item label="商品名称" prop="name">
      <el-input v-model="formData.name" placeholder="请输入商品名称" />
    </el-form-item>

    <el-form-item label="价格" prop="price">
      <el-input-number
          v-model="formData.price"
          :min="0"
          :precision="2"
          :step="1"
          placeholder="请输入价格"
          style="width: 100%"
      />
    </el-form-item>

    <el-form-item label="库存" prop="stock">
      <el-input-number
          v-model="formData.stock"
          :min="0"
          :step="1"
          placeholder="请输入库存"
          style="width: 100%"
      />
    </el-form-item>

    <el-form-item label="状态" prop="status">
      <el-switch
          v-model="formData.status"
          :active-value="true"
          :inactive-value="false"
          active-text="上架"
          inactive-text="下架"
      />
    </el-form-item>

    <el-form-item label="商品图片" prop="image">
      <!-- 方案1：直接输入图片URL -->
      <el-input
          v-model="formData.image"
          placeholder="请输入图片URL地址"
      />
      <small style="color: #666; display: block; margin-top: 5px;">
        例如：https://example.com/image.jpg 或 /images/product.jpg
      </small>

      <!-- 方案2：上传图片（需要后端支持） -->
      <!-- 这里暂时注释掉上传功能，因为需要后端上传接口 -->
      <!--
      <el-upload
          class="image-upload"
          action="/api/upload"
          :show-file-list="false"
          :on-success="handleUploadSuccess"
          :on-error="handleUploadError"
      >
        <el-button type="primary">上传图片</el-button>
        <template #tip>
          <div class="el-upload__tip">
            支持 JPG/PNG 格式，大小不超过 2MB
          </div>
        </template>
      </el-upload>
      -->

      <!-- 图片预览 -->
      <div v-if="formData.image" class="image-preview">
        <img :src="formData.image" alt="商品图片" @error="handleImageError" />
        <el-button type="text" @click="formData.image = ''" size="small">清除</el-button>
      </div>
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
  name: '',
  price: 0,
  stock: 0,
  status: true,
  image: ''
})

const rules = {
  name: [
    { required: true, message: '请输入商品名称', trigger: 'blur' },
    { min: 2, max: 100, message: '商品名称长度在2-100个字符之间', trigger: 'blur' }
  ],
  price: [
    { required: true, message: '请输入价格', trigger: 'blur' },
    { type: 'number', min: 0, message: '价格不能为负数', trigger: 'blur' }
  ],
  stock: [
    { required: true, message: '请输入库存', trigger: 'blur' },
    { type: 'number', min: 0, message: '库存不能为负数', trigger: 'blur' }
  ]
}

// 当传入数据时，初始化表单
watch(() => props.data, (newData) => {
  if (newData) {
    Object.assign(formData, {
      id: newData.id || null,
      name: newData.name || '',
      price: newData.price || 0,
      stock: newData.stock || 0,
      status: !!newData.status, // 转换为布尔值
      image: newData.image || '' // 注意字段名是image，不是imageUrl
    })
  } else {
    // 重置表单（新增模式）
    Object.assign(formData, {
      id: null,
      name: '',
      price: 0,
      stock: 0,
      status: true,
      image: ''
    })
  }
}, { immediate: true })

// 图片上传成功处理（如果启用上传功能）
const handleUploadSuccess = (response) => {
  if (response.success) {
    formData.image = response.data.url
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(response.message || '图片上传失败')
  }
}

// 图片上传错误处理
const handleUploadError = (error) => {
  ElMessage.error('图片上传失败: ' + error.message)
}

// 图片加载错误处理
const handleImageError = (e) => {
  console.warn('图片加载失败:', e.target.src)
  e.target.style.display = 'none'
}

const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    const valid = await formRef.value.validate()
    if (valid) {
      loading.value = true

      // 准备提交的数据
      const submitData = {
        ...formData,
        status: formData.status ? 1 : 0, // 转换为数字：1为上架，0为下架
        // 移除不存在的description字段
        // 确保image字段存在
      }

      // 移除undefined和空字段
      Object.keys(submitData).forEach(key => {
        if (submitData[key] === undefined || submitData[key] === null) {
          delete submitData[key]
        }
      })

      emit('submit', submitData)
    }
  } catch (error) {
    console.error('表单验证失败:', error)
    ElMessage.error('表单验证失败，请检查填写内容')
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
.image-upload {
  .el-upload__tip {
    margin-top: 8px;
    color: var(--text-secondary);
    font-size: 12px;
  }
}

.image-preview {
  margin-top: 12px;
  display: flex;
  align-items: center;
  gap: 12px;

  img {
    max-width: 100px;
    max-height: 100px;
    border-radius: 4px;
    border: 1px solid #dcdfe6;
  }
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>