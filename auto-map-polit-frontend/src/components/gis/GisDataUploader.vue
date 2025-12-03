<template>
  <div class="gis-data-uploader">
    <h3>GIS数据上传</h3>
    
    <!-- 数据类型选择 -->
    <div class="form-group">
      <label class="form-label">数据类型</label>
      <select v-model="dataType" class="form-control">
        <option value="shapefile">Shapefile</option>
        <option value="geojson">GeoJSON</option>
        <option value="kml">KML</option>
        <option value="csv">CSV (带经纬度)</option>
      </select>
    </div>
    
    <!-- 文件上传 -->
    <div class="form-group">
      <label class="form-label">选择文件</label>
      <div class="file-upload-area">
        <input 
          type="file" 
          ref="fileInput" 
          @change="handleFileSelect" 
          :accept="acceptedFileTypes" 
          multiple
          class="file-input"
        />
        <div 
          class="upload-dropzone" 
          @dragover.prevent="handleDragOver"
          @drop.prevent="handleDrop"
          :class="{ 'drag-over': isDragging }"
        >
          <div class="upload-icon">📁</div>
          <p>拖拽文件到这里或点击选择</p>
          <p class="upload-hint">{{ fileHint }}</p>
          <button type="button" class="btn btn-primary" @click="triggerFileInput">
            选择文件
          </button>
        </div>
      </div>
    </div>
    
    <!-- 文件列表 -->
    <div v-if="selectedFiles.length > 0" class="file-list">
      <div 
        v-for="(file, index) in selectedFiles" 
        :key="index" 
        class="file-item"
      >
        <div class="file-info">
          <div class="file-name">{{ file.name }}</div>
          <div class="file-size">{{ formatFileSize(file.size) }}</div>
        </div>
        <button @click="removeFile(index)" class="file-remove">×</button>
      </div>
    </div>
    
    <!-- 数据预览 (仅对CSV有效) -->
    <div v-if="dataType === 'csv' && csvPreview.length > 0" class="data-preview">
      <h4>数据预览</h4>
      <div class="table-container">
        <table class="preview-table">
          <thead>
            <tr>
              <th v-for="header in csvHeaders" :key="header">{{ header }}</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(row, index) in csvPreview" :key="index">
              <td v-for="(cell, cellIndex) in row" :key="cellIndex">{{ cell }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
    
    <!-- 坐标字段映射 (仅对CSV有效) -->
    <div v-if="dataType === 'csv' && csvHeaders.length > 0" class="coordinate-mapping">
      <h4>坐标字段映射</h4>
      <div class="form-row">
        <div class="form-group">
          <label class="form-label">经度字段</label>
          <select v-model="longitudeField" class="form-control">
            <option value="">请选择</option>
            <option v-for="header in csvHeaders" :key="header" :value="header">
              {{ header }}
            </option>
          </select>
        </div>
        <div class="form-group">
          <label class="form-label">纬度字段</label>
          <select v-model="latitudeField" class="form-control">
            <option value="">请选择</option>
            <option v-for="header in csvHeaders" :key="header" :value="header">
              {{ header }}
            </option>
          </select>
        </div>
      </div>
    </div>
    
    <!-- 数据集信息 -->
    <div class="dataset-info">
      <h4>数据集信息</h4>
      <div class="form-group">
        <label class="form-label">数据集名称</label>
        <input 
          v-model="datasetName" 
          type="text" 
          class="form-control" 
          placeholder="请输入数据集名称"
        />
      </div>
      <div class="form-group">
        <label class="form-label">描述</label>
        <textarea 
          v-model="datasetDescription" 
          class="form-control" 
          rows="3" 
          placeholder="请输入数据集描述"
        ></textarea>
      </div>
    </div>
    
    <!-- 操作按钮 -->
    <div class="form-actions">
      <button 
        @click="cancelUpload" 
        class="btn btn-secondary"
      >
        取消
      </button>
      <button 
        @click="uploadData" 
        class="btn btn-primary"
        :disabled="!canUpload"
        :class="{ loading: uploading }"
      >
        <span v-if="uploading" class="btn-loading-spinner"></span>
        {{ uploading ? '上传中...' : '上传数据' }}
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, reactive } from 'vue'
import { useApi } from '@/composables/useApi'

// 使用API组合函数
const { uploadGisData } = useApi()

// 响应式数据
const dataType = ref('shapefile')
const selectedFiles = ref<File[]>([])
const isDragging = ref(false)
const csvHeaders = ref<string[]>([])
const csvPreview = ref<any[][]>([])
const longitudeField = ref('')
const latitudeField = ref('')
const datasetName = ref('')
const datasetDescription = ref('')
const uploading = ref(false)
const fileInput = ref<HTMLInputElement | null>(null)

// 计算属性
const acceptedFileTypes = computed(() => {
  switch (dataType.value) {
    case 'shapefile':
      return '.zip,.shp,.shx,.dbf'
    case 'geojson':
      return '.geojson,.json'
    case 'kml':
      return '.kml,.kmz'
    case 'csv':
      return '.csv'
    default:
      return '*'
  }
})

const fileHint = computed(() => {
  switch (dataType.value) {
    case 'shapefile':
      return '支持 .zip, .shp, .shx, .dbf 格式'
    case 'geojson':
      return '支持 .geojson, .json 格式'
    case 'kml':
      return '支持 .kml, .kmz 格式'
    case 'csv':
      return '支持 .csv 格式'
    default:
      return '支持常见GIS数据格式'
  }
})

const canUpload = computed(() => {
  if (selectedFiles.value.length === 0) return false
  if (!datasetName.value.trim()) return false
  if (dataType.value === 'csv' && (!longitudeField.value || !latitudeField.value)) return false
  return true
})

// 方法
const triggerFileInput = () => {
  if (fileInput.value) {
    fileInput.value.click()
  }
}

const handleFileSelect = (event: Event) => {
  const target = event.target as HTMLInputElement
  if (target.files) {
    processFiles(Array.from(target.files))
  }
}

const handleDragOver = () => {
  isDragging.value = true
}

const handleDrop = (event: DragEvent) => {
  isDragging.value = false
  if (event.dataTransfer && event.dataTransfer.files) {
    processFiles(Array.from(event.dataTransfer.files))
  }
}

const processFiles = (files: File[]) => {
  selectedFiles.value = files
  
  // 如果是CSV文件，解析前几行用于预览
  if (dataType.value === 'csv' && files.length > 0) {
    parseCsvFile(files[0])
  }
}

const parseCsvFile = (file: File) => {
  const reader = new FileReader()
  reader.onload = (e) => {
    const content = e.target?.result as string
    if (content) {
      const lines = content.split('\n').slice(0, 6) // 只取前5行数据+1行标题
      csvHeaders.value = lines[0].split(',').map(h => h.trim())
      csvPreview.value = lines.slice(1).map(line => 
        line.split(',').map(cell => cell.trim())
      )
    }
  }
  reader.readAsText(file)
}

const removeFile = (index: number) => {
  selectedFiles.value.splice(index, 1)
  if (dataType.value === 'csv') {
    csvHeaders.value = []
    csvPreview.value = []
    longitudeField.value = ''
    latitudeField.value = ''
  }
}

const cancelUpload = () => {
  selectedFiles.value = []
  csvHeaders.value = []
  csvPreview.value = []
  longitudeField.value = ''
  latitudeField.value = ''
  datasetName.value = ''
  datasetDescription.value = ''
}

const uploadData = async () => {
  if (!canUpload.value) return
  
  uploading.value = true
  
  try {
    // 准备上传数据
    const formData = new FormData()
    selectedFiles.value.forEach(file => {
      formData.append('files', file)
    })
    
    formData.append('dataType', dataType.value)
    formData.append('datasetName', datasetName.value)
    formData.append('datasetDescription', datasetDescription.value)
    
    if (dataType.value === 'csv') {
      formData.append('longitudeField', longitudeField.value)
      formData.append('latitudeField', latitudeField.value)
    }
    
    // 调用API上传数据
    const response = await uploadGisData(formData)
    
    if (response.code === 200) {
      // 上传成功
      alert('数据上传成功')
      cancelUpload()
    } else {
      // 上传失败
      alert(`上传失败: ${response.message}`)
    }
  } catch (error) {
    console.error('上传错误:', error)
    alert('上传过程中发生错误')
  } finally {
    uploading.value = false
  }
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
.gis-data-uploader {
  background: white;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.form-group {
  margin-bottom: 20px;
}

.form-label {
  display: block;
  margin-bottom: 5px;
  font-weight: 500;
  color: #333;
}

.form-control {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
}

.form-control:focus {
  outline: none;
  border-color: #007bff;
  box-shadow: 0 0 0 3px rgba(0, 123, 255, 0.1);
}

.form-row {
  display: flex;
  gap: 20px;
}

.form-row .form-group {
  flex: 1;
}

.file-upload-area {
  position: relative;
}

.file-input {
  display: none;
}

.upload-dropzone {
  border: 2px dashed #ddd;
  border-radius: 8px;
  padding: 30px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
}

.upload-dropzone:hover,
.upload-dropzone.drag-over {
  border-color: #007bff;
  background-color: rgba(0, 123, 255, 0.05);
}

.upload-icon {
  font-size: 48px;
  margin-bottom: 15px;
}

.upload-hint {
  font-size: 14px;
  color: #666;
  margin: 10px 0;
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
  margin: 20px 0;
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

.data-preview {
  margin: 20px 0;
}

.data-preview h4 {
  margin-bottom: 10px;
  color: #333;
}

.table-container {
  max-height: 200px;
  overflow-y: auto;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.preview-table {
  width: 100%;
  border-collapse: collapse;
}

.preview-table th,
.preview-table td {
  padding: 8px 12px;
  text-align: left;
  border-bottom: 1px solid #eee;
  white-space: nowrap;
}

.preview-table th {
  background-color: #f8f9fa;
  font-weight: 600;
  position: sticky;
  top: 0;
}

.coordinate-mapping {
  margin: 20px 0;
}

.coordinate-mapping h4 {
  margin-bottom: 10px;
  color: #333;
}

.dataset-info {
  margin: 20px 0;
}

.dataset-info h4 {
  margin-bottom: 10px;
  color: #333;
}

.form-actions {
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