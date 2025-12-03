<template>
  <div class="file-upload" :class="{ 'dragover': isDragOver }">
    <!-- 上传区域 -->
    <div 
      class="upload-area" 
      @dragenter.prevent="handleDragEnter"
      @dragover.prevent="handleDragOver"
      @dragleave.prevent="handleDragLeave"
      @drop.prevent="handleDrop"
      @click="triggerFileInput"
    >
      <input 
        ref="fileInput" 
        type="file" 
        :accept="accept" 
        :multiple="multiple" 
        @change="handleFileChange" 
        class="file-input"
      />
      
      <div class="upload-content">
        <div class="upload-icon">📁</div>
        <p class="upload-text">{{ uploadText }}</p>
        <p class="upload-hint" v-if="hint">{{ hint }}</p>
        <button type="button" class="btn btn-primary">选择文件</button>
      </div>
    </div>
    
    <!-- 文件列表 -->
    <div v-if="fileList.length > 0" class="file-list">
      <div 
        v-for="(file, index) in fileList" 
        :key="index" 
        class="file-item"
        :class="{ 'file-error': file.status === 'error' }"
      >
        <div class="file-info">
          <div class="file-name">{{ file.name }}</div>
          <div class="file-size">{{ formatFileSize(file.size) }}</div>
        </div>
        <div class="file-status">
          <div v-if="file.status === 'uploading'" class="file-progress">
            <div 
              class="file-progress-bar" 
              :style="{ width: file.progress + '%' }"
            ></div>
          </div>
          <div v-else-if="file.status === 'success'" class="file-success">✓</div>
          <div v-else-if="file.status === 'error'" class="file-error-msg">✗ {{ file.errorMessage }}</div>
          <button 
            v-else 
            @click="removeFile(index)" 
            class="file-remove"
            aria-label="移除文件"
          >
            ×
          </button>
        </div>
      </div>
    </div>
    
    <!-- 操作按钮 -->
    <div v-if="fileList.length > 0" class="upload-actions">
      <button 
        @click="clearAll" 
        class="btn btn-secondary"
        :disabled="isUploading"
      >
        清空
      </button>
      <button 
        @click="uploadFiles" 
        class="btn btn-primary"
        :disabled="isUploading || !canUpload"
        :class="{ loading: isUploading }"
      >
        <span v-if="isUploading" class="btn-loading-spinner"></span>
        {{ uploadButtonText }}
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, reactive } from 'vue'

// 定义文件对象接口
interface UploadFile {
  name: string
  size: number
  type: string
  lastModified: number
  status: 'ready' | 'uploading' | 'success' | 'error'
  progress: number
  errorMessage?: string
  raw: File
}

// 定义属性
interface Props {
  accept?: string
  multiple?: boolean
  maxSize?: number // bytes
  maxCount?: number
  autoUpload?: boolean
  uploadText?: string
  hint?: string
  uploadUrl?: string
}

const props = withDefaults(defineProps<Props>(), {
  accept: '*',
  multiple: false,
  maxSize: 10 * 1024 * 1024, // 10MB
  maxCount: 5,
  autoUpload: false,
  uploadText: '点击或拖拽文件到此处上传',
  hint: '支持常见文件格式，单个文件最大10MB',
  uploadUrl: '/api/upload'
})

// 定义事件
const emit = defineEmits<{
  (e: 'file-change', files: UploadFile[]): void
  (e: 'upload-success', response: any): void
  (e: 'upload-error', error: any): void
}>()

// 响应式数据
const fileInput = ref<HTMLInputElement | null>(null)
const isDragOver = ref(false)
const isUploading = ref(false)
const fileList = ref<UploadFile[]>([])

// 计算属性
const canUpload = computed(() => {
  return fileList.value.some(file => file.status === 'ready')
})

const uploadButtonText = computed(() => {
  return isUploading.value ? '上传中...' : '开始上传'
})

// 方法
const triggerFileInput = () => {
  if (fileInput.value) {
    fileInput.value.click()
  }
}

const handleFileChange = (event: Event) => {
  const target = event.target as HTMLInputElement
  if (target.files) {
    addFiles(Array.from(target.files))
  }
}

const handleDragEnter = () => {
  isDragOver.value = true
}

const handleDragOver = () => {
  isDragOver.value = true
}

const handleDragLeave = () => {
  isDragOver.value = false
}

const handleDrop = (event: DragEvent) => {
  isDragOver.value = false
  if (event.dataTransfer && event.dataTransfer.files) {
    addFiles(Array.from(event.dataTransfer.files))
  }
}

const addFiles = (files: File[]) => {
  // 检查文件数量限制
  if (!props.multiple && files.length > 1) {
    files = [files[0]]
  }
  
  if (fileList.value.length + files.length > props.maxCount) {
    alert(`最多只能上传 ${props.maxCount} 个文件`)
    return
  }
  
  // 处理每个文件
  for (const file of files) {
    // 检查文件大小
    if (file.size > props.maxSize) {
      fileList.value.push({
        name: file.name,
        size: file.size,
        type: file.type,
        lastModified: file.lastModified,
        status: 'error',
        progress: 0,
        errorMessage: '文件过大',
        raw: file
      })
      continue
    }
    
    // 添加文件到列表
    fileList.value.push({
      name: file.name,
      size: file.size,
      type: file.type,
      lastModified: file.lastModified,
      status: 'ready',
      progress: 0,
      raw: file
    })
  }
  
  // 触发文件变化事件
  emit('file-change', fileList.value)
  
  // 如果启用了自动上传，则开始上传
  if (props.autoUpload) {
    uploadFiles()
  }
}

const removeFile = (index: number) => {
  fileList.value.splice(index, 1)
}

const clearAll = () => {
  fileList.value = []
}

const uploadFiles = async () => {
  if (isUploading.value) return
  
  isUploading.value = true
  
  try {
    // 获取所有准备上传的文件
    const readyFiles = fileList.value.filter(file => file.status === 'ready')
    
    // 逐个上传文件
    for (const file of readyFiles) {
      await uploadFile(file)
    }
    
    // 检查是否所有文件都上传成功
    const successCount = fileList.value.filter(file => file.status === 'success').length
    if (successCount === fileList.value.length) {
      // 所有文件上传成功
      emit('upload-success', { message: '所有文件上传成功' })
    }
  } catch (error) {
    emit('upload-error', error)
  } finally {
    isUploading.value = false
  }
}

const uploadFile = (file: UploadFile): Promise<void> => {
  return new Promise((resolve, reject) => {
    // 更新文件状态为上传中
    file.status = 'uploading'
    file.progress = 0
    
    // 模拟上传进度
    const interval = setInterval(() => {
      if (file.progress < 95) {
        file.progress += 5
      }
    }, 100)
    
    // 模拟上传请求
    setTimeout(() => {
      clearInterval(interval)
      file.progress = 100
      
      // 模拟上传结果（80%概率成功）
      if (Math.random() > 0.2) {
        file.status = 'success'
        resolve()
      } else {
        file.status = 'error'
        file.errorMessage = '上传失败，请重试'
        reject(new Error('上传失败'))
      }
    }, 2000)
  })
}

const formatFileSize = (bytes: number): string => {
  if (bytes === 0) return '0 Bytes'
  
  const k = 1024
  const sizes = ['Bytes', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}
</script>

<style scoped>
.file-upload {
  border: 2px dashed #ddd;
  border-radius: 8px;
  padding: 20px;
  transition: all 0.3s;
}

.file-upload.dragover {
  border-color: #007bff;
  background-color: rgba(0, 123, 255, 0.05);
}

.upload-area {
  text-align: center;
  cursor: pointer;
  padding: 30px;
  position: relative;
}

.file-input {
  display: none;
}

.upload-icon {
  font-size: 48px;
  margin-bottom: 15px;
}

.upload-text {
  font-size: 16px;
  color: #333;
  margin-bottom: 5px;
}

.upload-hint {
  font-size: 14px;
  color: #666;
  margin-bottom: 15px;
}

.btn {
  padding: 8px 16px;
  border: 1px solid transparent;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.2s;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.btn-primary {
  background-color: #007bff;
  color: white;
}

.btn-primary:hover:not(:disabled) {
  background-color: #0069d9;
}

.btn-secondary {
  background-color: #e9ecef;
  border-color: #ced4da;
  color: #495057;
}

.btn-secondary:hover:not(:disabled) {
  background-color: #dde2e6;
  border-color: #bbc2c9;
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn.loading {
  position: relative;
  pointer-events: none;
}

.btn-loading-spinner {
  width: 16px;
  height: 16px;
  border: 2px solid transparent;
  border-top-color: currentColor;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-right: 8px;
}

.file-list {
  margin-top: 20px;
}

.file-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px;
  border: 1px solid #eee;
  border-radius: 4px;
  margin-bottom: 10px;
}

.file-item.file-error {
  border-color: #f44336;
  background-color: #ffebee;
}

.file-info {
  flex: 1;
}

.file-name {
  font-weight: 500;
  color: #333;
  margin-bottom: 3px;
}

.file-size {
  font-size: 12px;
  color: #666;
}

.file-status {
  width: 100px;
  text-align: right;
}

.file-progress {
  width: 100%;
  height: 4px;
  background-color: #e0e0e0;
  border-radius: 2px;
  overflow: hidden;
}

.file-progress-bar {
  height: 100%;
  background-color: #4CAF50;
  transition: width 0.3s;
}

.file-success {
  color: #4CAF50;
  font-weight: bold;
}

.file-error-msg {
  color: #f44336;
  font-size: 12px;
}

.file-remove {
  background: none;
  border: none;
  font-size: 20px;
  cursor: pointer;
  color: #999;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  transition: all 0.2s;
}

.file-remove:hover {
  background-color: #f5f5f5;
  color: #333;
}

.upload-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}
</style>