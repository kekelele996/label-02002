<template>
  <div class="file-uploader">
    <el-upload
      ref="uploadRef"
      class="uploader"
      :action="uploadAction"
      :show-file-list="false"
      :before-upload="beforeUpload"
      :on-success="handleSuccess"
      :on-error="handleError"
      :on-progress="handleProgress"
      accept="image/jpeg,image/png,image/gif"
    >
      <div v-if="modelValue" class="preview">
        <img :src="previewUrl" alt="凭证预览" />
        <div class="preview-actions">
          <el-button type="primary" size="small" @click.stop="handlePreview">
            <el-icon><ZoomIn /></el-icon>
          </el-button>
          <el-button type="danger" size="small" @click.stop="handleRemove">
            <el-icon><Delete /></el-icon>
          </el-button>
        </div>
      </div>
      <div v-else class="upload-trigger">
        <el-icon v-if="!uploading" class="upload-icon"><Plus /></el-icon>
        <el-icon v-else class="upload-icon is-loading"><Loading /></el-icon>
        <div class="upload-text">
          {{ uploading ? `上传中 ${progress}%` : '点击上传凭证' }}
        </div>
      </div>
    </el-upload>
    
    <div class="upload-tip">
      支持 jpg、png、gif 格式，最大 5MB
    </div>
    
    <!-- 图片预览 -->
    <el-dialog v-model="previewVisible" title="凭证预览" width="600px">
      <div class="preview-dialog">
        <img :src="previewUrl" alt="凭证图片" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Delete, ZoomIn, Loading } from '@element-plus/icons-vue'
import { getFileUrl } from '@/api/file'

const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['update:modelValue'])

const uploadRef = ref(null)
const uploading = ref(false)
const progress = ref(0)
const previewVisible = ref(false)

const uploadAction = '/api/files'

const previewUrl = computed(() => {
  return props.modelValue ? getFileUrl(props.modelValue) : ''
})

const beforeUpload = (file) => {
  // 验证文件类型
  const allowedTypes = ['image/jpeg', 'image/png', 'image/gif']
  if (!allowedTypes.includes(file.type)) {
    ElMessage.error('只支持 jpg、png、gif 格式的图片')
    return false
  }
  
  // 验证文件大小 (5MB)
  const maxSize = 5 * 1024 * 1024
  if (file.size > maxSize) {
    ElMessage.error('文件大小不能超过 5MB')
    return false
  }
  
  uploading.value = true
  progress.value = 0
  return true
}

const handleProgress = (event) => {
  progress.value = Math.round(event.percent || 0)
}

const handleSuccess = (response) => {
  uploading.value = false
  
  if (response.code === 200 && response.data?.filename) {
    emit('update:modelValue', response.data.filename)
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

const handleError = () => {
  uploading.value = false
  ElMessage.error('上传失败，请重试')
}

const handleRemove = () => {
  emit('update:modelValue', '')
}

const handlePreview = () => {
  previewVisible.value = true
}
</script>

<style lang="scss" scoped>
.file-uploader {
  .uploader {
    :deep(.el-upload) {
      border: 1px dashed #d9d9d9;
      border-radius: 8px;
      cursor: pointer;
      overflow: hidden;
      transition: border-color 0.3s;
      
      &:hover {
        border-color: #409eff;
      }
    }
  }
  
  .upload-trigger {
    width: 148px;
    height: 148px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    background-color: #fafafa;
    
    .upload-icon {
      font-size: 28px;
      color: #8c939d;
      margin-bottom: 8px;
      
      &.is-loading {
        animation: rotating 2s linear infinite;
      }
    }
    
    .upload-text {
      font-size: 12px;
      color: #8c939d;
    }
  }
  
  .preview {
    width: 148px;
    height: 148px;
    position: relative;
    
    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
    
    .preview-actions {
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 8px;
      background-color: rgba(0, 0, 0, 0.5);
      opacity: 0;
      transition: opacity 0.3s;
    }
    
    &:hover .preview-actions {
      opacity: 1;
    }
  }
  
  .upload-tip {
    margin-top: 8px;
    font-size: 12px;
    color: #909399;
  }
}

.preview-dialog {
  text-align: center;
  
  img {
    max-width: 100%;
    max-height: 400px;
    border-radius: 4px;
  }
}

@keyframes rotating {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}
</style>
