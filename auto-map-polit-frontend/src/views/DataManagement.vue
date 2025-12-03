<template>
  <div class="data-management">
    <h1>GIS数据管理</h1>
    
    <div class="toolbar">
      <button class="primary-btn" @click="showUploadModal = true">
        上传数据集
      </button>
      <div class="search-box">
        <input 
          type="text" 
          placeholder="搜索数据集..." 
          v-model="searchQuery"
        />
        <button>🔍</button>
      </div>
    </div>
    
    <div class="datasets-grid">
      <div 
        class="dataset-card" 
        v-for="dataset in filteredDatasets" 
        :key="dataset.id"
        @click="selectDataset(dataset)"
      >
        <div class="card-header">
          <h3>{{ dataset.name }}</h3>
          <span class="data-type" :class="dataset.dataType.toLowerCase()">
            {{ dataset.dataType }}
          </span>
        </div>
        <div class="card-body">
          <p>{{ dataset.description || '暂无描述' }}</p>
          <div class="dataset-info">
            <div class="info-item">
              <span class="label">记录数:</span>
              <span>{{ dataset.recordCount || 0 }}</span>
            </div>
            <div class="info-item">
              <span class="label">坐标系:</span>
              <span>{{ dataset.coordinateSystem || '未知' }}</span>
            </div>
            <div class="info-item">
              <span class="label">更新时间:</span>
              <span>{{ formatDate(dataset.updatedAt) }}</span>
            </div>
          </div>
        </div>
        <div class="card-footer">
          <button class="action-btn" @click.stop="viewDetails(dataset)">
            查看详情
          </button>
          <button class="action-btn danger" @click.stop="deleteDataset(dataset.id)">
            删除
          </button>
        </div>
      </div>
    </div>
    
    <!-- 上传数据集模态框 -->
    <div class="modal" v-if="showUploadModal">
      <div class="modal-content">
        <div class="modal-header">
          <h2>上传数据集</h2>
          <button class="close-btn" @click="showUploadModal = false">×</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="uploadDataset">
            <div class="form-group">
              <label>数据集名称:</label>
              <input 
                type="text" 
                v-model="newDataset.name" 
                required 
              />
            </div>
            <div class="form-group">
              <label>描述:</label>
              <textarea v-model="newDataset.description"></textarea>
            </div>
            <div class="form-group">
              <label>数据类型:</label>
              <select v-model="newDataset.dataType" required>
                <option value="POINT">点数据</option>
                <option value="LINE">线数据</option>
                <option value="POLYGON">面数据</option>
                <option value="RASTER">栅格数据</option>
                <option value="OTHER">其他</option>
              </select>
            </div>
            <div class="form-group">
              <label>坐标系:</label>
              <input 
                type="text" 
                v-model="newDataset.coordinateSystem" 
                placeholder="EPSG:4326"
              />
            </div>
            <div class="form-group">
              <label>选择文件:</label>
              <input 
                type="file" 
                @change="handleFileSelect"
                accept=".geojson,.shp,.json,.csv"
                required
              />
            </div>
            <div class="form-actions">
              <button type="button" @click="showUploadModal = false">
                取消
              </button>
              <button type="submit" class="primary-btn">
                创建并上传
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'

// 数据集接口定义
interface Dataset {
  id: number
  name: string
  description: string
  dataType: string
  coordinateSystem: string
  recordCount: number
  fileSize: number
  updatedAt: string
  isActive: boolean
}

// 响应式数据
const datasets = ref<Dataset[]>([])
const searchQuery = ref('')
const showUploadModal = ref(false)
const selectedFile = ref<File | null>(null)

const newDataset = ref({
  name: '',
  description: '',
  dataType: 'POINT',
  coordinateSystem: 'EPSG:4326'
})

// 计算属性
const filteredDatasets = computed(() => {
  if (!searchQuery.value) return datasets.value
  const query = searchQuery.value.toLowerCase()
  return datasets.value.filter(dataset => 
    dataset.name.toLowerCase().includes(query) ||
    dataset.description?.toLowerCase().includes(query)
  )
})

// 方法
const formatDate = (dateString: string) => {
  if (!dateString) return '未知'
  return new Date(dateString).toLocaleDateString('zh-CN')
}

const handleFileSelect = (event: Event) => {
  const target = event.target as HTMLInputElement
  if (target.files && target.files.length > 0) {
    selectedFile.value = target.files[0]
  }
}

const uploadDataset = () => {
  // 这里应该是调用后端API上传数据集
  console.log('上传数据集:', newDataset.value, selectedFile.value)
  // 重置表单
  newDataset.value = {
    name: '',
    description: '',
    dataType: 'POINT',
    coordinateSystem: 'EPSG:4326'
  }
  selectedFile.value = null
  showUploadModal.value = false
  // 模拟添加到列表
  loadDatasets()
}

const selectDataset = (dataset: Dataset) => {
  console.log('选中数据集:', dataset)
}

const viewDetails = (dataset: Dataset) => {
  console.log('查看详情:', dataset)
}

const deleteDataset = (id: number) => {
  if (confirm('确定要删除这个数据集吗？')) {
    // 这里应该是调用后端API删除数据集
    console.log('删除数据集:', id)
    loadDatasets()
  }
}

const loadDatasets = () => {
  // 模拟从后端加载数据集
  datasets.value = [
    {
      id: 1,
      name: '北京市行政区划',
      description: '北京市各区县行政边界数据',
      dataType: 'POLYGON',
      coordinateSystem: 'EPSG:4326',
      recordCount: 16,
      fileSize: 256000,
      updatedAt: '2023-06-15T10:30:00Z',
      isActive: true
    },
    {
      id: 2,
      name: '上海地铁线路',
      description: '上海市地铁线路分布数据',
      dataType: 'LINE',
      coordinateSystem: 'EPSG:4326',
      recordCount: 18,
      fileSize: 128000,
      updatedAt: '2023-06-10T14:20:00Z',
      isActive: true
    },
    {
      id: 3,
      name: '全国主要城市',
      description: '中国主要城市地理位置数据',
      dataType: 'POINT',
      coordinateSystem: 'EPSG:4326',
      recordCount: 342,
      fileSize: 64000,
      updatedAt: '2023-06-05T09:15:00Z',
      isActive: true
    }
  ]
}

// 生命周期钩子
onMounted(() => {
  loadDatasets()
})
</script>

<style scoped>
.data-management {
  padding: 20px;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.primary-btn {
  background: #0066cc;
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: background 0.3s;
}

.primary-btn:hover {
  background: #0052a3;
}

.search-box {
  display: flex;
}

.search-box input {
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 4px 0 0 4px;
  outline: none;
}

.search-box button {
  background: #f5f5f5;
  border: 1px solid #ddd;
  border-left: none;
  border-radius: 0 4px 4px 0;
  padding: 8px 12px;
  cursor: pointer;
}

.datasets-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.dataset-card {
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 16px;
  cursor: pointer;
  transition: all 0.3s;
  background: white;
}

.dataset-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.card-header h3 {
  margin: 0;
  font-size: 18px;
  color: #333;
}

.data-type {
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: bold;
}

.data-type.point {
  background: #e3f2fd;
  color: #1976d2;
}

.data-type.line {
  background: #e8f5e9;
  color: #388e3c;
}

.data-type.polygon {
  background: #fff3e0;
  color: #f57c00;
}

.data-type.raster {
  background: #fce4ec;
  color: #c2185b;
}

.card-body p {
  color: #666;
  margin-bottom: 16px;
  font-size: 14px;
}

.dataset-info {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
}

.label {
  color: #999;
}

.card-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #eee;
}

.action-btn {
  padding: 6px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  background: white;
  cursor: pointer;
  font-size: 13px;
  transition: all 0.3s;
}

.action-btn:hover {
  background: #f5f5f5;
}

.action-btn.danger:hover {
  background: #ffebee;
  color: #f44336;
}

/* Modal Styles */
.modal {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: 8px;
  width: 500px;
  max-width: 90%;
  max-height: 90%;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #eee;
}

.modal-header h2 {
  margin: 0;
  font-size: 20px;
}

.close-btn {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #999;
}

.close-btn:hover {
  color: #333;
}

.modal-body {
  padding: 20px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: bold;
  color: #333;
}

.form-group input,
.form-group select,
.form-group textarea {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
  box-sizing: border-box;
}

.form-group textarea {
  min-height: 80px;
  resize: vertical;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.form-actions button {
  padding: 10px 20px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}

.form-actions button[type="button"] {
  background: #f5f5f5;
  border: 1px solid #ddd;
}

.form-actions button[type="submit"] {
  background: #0066cc;
  color: white;
  border: none;
}
</style>