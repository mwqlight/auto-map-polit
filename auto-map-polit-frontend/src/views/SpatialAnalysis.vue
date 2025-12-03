<template>
  <div class="spatial-analysis">
    <h1>空间分析工具</h1>
    
    <div class="analysis-tools">
      <div class="tool-card" @click="setCurrentTool('buffer')">
        <div class="tool-icon">⭕</div>
        <h3>缓冲区分析</h3>
        <p>创建指定距离的缓冲区域</p>
      </div>
      
      <div class="tool-card" @click="setCurrentTool('intersection')">
        <div class="tool-icon">⨅</div>
        <h3>叠加分析</h3>
        <p>计算两个图层的交集</p>
      </div>
      
      <div class="tool-card" @click="setCurrentTool('union')">
        <div class="tool-icon">∪</div>
        <h3>并集分析</h3>
        <p>合并两个图层的所有要素</p>
      </div>
      
      <div class="tool-card" @click="setCurrentTool('difference')">
        <div class="tool-icon">−</div>
        <h3>差集分析</h3>
        <p>计算两个图层的差异部分</p>
      </div>
      
      <div class="tool-card" @click="setCurrentTool('measure')">
        <div class="tool-icon">📏</div>
        <h3>测量工具</h3>
        <p>测量距离、面积和周长</p>
      </div>
      
      <div class="tool-card" @click="setCurrentTool('nearest')">
        <div class="tool-icon">📍</div>
        <h3>最近邻分析</h3>
        <p>查找最近的要素</p>
      </div>
    </div>
    
    <!-- 缓冲区分析面板 -->
    <div class="analysis-panel" v-if="currentTool === 'buffer'">
      <h2>缓冲区分析</h2>
      <div class="panel-content">
        <div class="form-group">
          <label>选择数据源:</label>
          <select v-model="bufferParams.sourceDataset">
            <option value="">请选择数据集</option>
            <option v-for="dataset in datasets" :key="dataset.id" :value="dataset.id">
              {{ dataset.name }}
            </option>
          </select>
        </div>
        
        <div class="form-group">
          <label>缓冲距离 (米):</label>
          <input 
            type="number" 
            v-model.number="bufferParams.distance" 
            min="1" 
            max="100000"
          />
        </div>
        
        <div class="form-group">
          <label>输出名称:</label>
          <input 
            type="text" 
            v-model="bufferParams.outputName" 
            placeholder="请输入结果数据集名称"
          />
        </div>
        
        <div class="actions">
          <button @click="resetBufferParams" class="secondary-btn">重置</button>
          <button @click="performBufferAnalysis" class="primary-btn">执行分析</button>
        </div>
      </div>
    </div>
    
    <!-- 叠加分析面板 -->
    <div class="analysis-panel" v-if="currentTool === 'intersection' || currentTool === 'union' || currentTool === 'difference'">
      <h2>{{ getOverlayTitle() }}</h2>
      <div class="panel-content">
        <div class="form-group">
          <label>第一个数据源:</label>
          <select v-model="overlayParams.firstDataset">
            <option value="">请选择数据集</option>
            <option v-for="dataset in datasets" :key="dataset.id" :value="dataset.id">
              {{ dataset.name }}
            </option>
          </select>
        </div>
        
        <div class="form-group">
          <label>第二个数据源:</label>
          <select v-model="overlayParams.secondDataset">
            <option value="">请选择数据集</option>
            <option v-for="dataset in datasets" :key="dataset.id" :value="dataset.id">
              {{ dataset.name }}
            </option>
          </select>
        </div>
        
        <div class="form-group">
          <label>输出名称:</label>
          <input 
            type="text" 
            v-model="overlayParams.outputName" 
            placeholder="请输入结果数据集名称"
          />
        </div>
        
        <div class="actions">
          <button @click="resetOverlayParams" class="secondary-btn">重置</button>
          <button @click="performOverlayAnalysis" class="primary-btn">执行分析</button>
        </div>
      </div>
    </div>
    
    <!-- 测量工具面板 -->
    <div class="analysis-panel" v-if="currentTool === 'measure'">
      <h2>测量工具</h2>
      <div class="panel-content">
        <div class="measurement-controls">
          <button 
            :class="{ active: measureMode === 'distance' }"
            @click="setMeasureMode('distance')"
          >
            距离测量
          </button>
          <button 
            :class="{ active: measureMode === 'area' }"
            @click="setMeasureMode('area')"
          >
            面积测量
          </button>
          <button 
            :class="{ active: measureMode === 'perimeter' }"
            @click="setMeasureMode('perimeter')"
          >
            周长测量
          </button>
        </div>
        
        <div class="measurement-result" v-if="measurementResult">
          <h3>测量结果</h3>
          <p>{{ measurementResult }}</p>
        </div>
        
        <div class="actions">
          <button @click="clearMeasurement" class="secondary-btn">清除</button>
          <button @click="startMeasuring" class="primary-btn">开始测量</button>
        </div>
      </div>
    </div>
    
    <!-- 最近邻分析面板 -->
    <div class="analysis-panel" v-if="currentTool === 'nearest'">
      <h2>最近邻分析</h2>
      <div class="panel-content">
        <div class="form-group">
          <label>目标数据集:</label>
          <select v-model="nearestParams.targetDataset">
            <option value="">请选择目标数据集</option>
            <option v-for="dataset in datasets" :key="dataset.id" :value="dataset.id">
              {{ dataset.name }}
            </option>
          </select>
        </div>
        
        <div class="form-group">
          <label>参考数据集:</label>
          <select v-model="nearestParams.referenceDataset">
            <option value="">请选择参考数据集</option>
            <option v-for="dataset in datasets" :key="dataset.id" :value="dataset.id">
              {{ dataset.name }}
            </option>
          </select>
        </div>
        
        <div class="form-group">
          <label>最大搜索距离 (米):</label>
          <input 
            type="number" 
            v-model.number="nearestParams.maxDistance" 
            min="1" 
            max="100000"
          />
        </div>
        
        <div class="form-group">
          <label>输出名称:</label>
          <input 
            type="text" 
            v-model="nearestParams.outputName" 
            placeholder="请输入结果数据集名称"
          />
        </div>
        
        <div class="actions">
          <button @click="resetNearestParams" class="secondary-btn">重置</button>
          <button @click="performNearestAnalysis" class="primary-btn">执行分析</button>
        </div>
      </div>
    </div>
    
    <!-- 结果展示区域 -->
    <div class="results-section" v-if="analysisResults.length > 0">
      <h2>分析结果</h2>
      <div class="results-list">
        <div 
          class="result-item" 
          v-for="(result, index) in analysisResults" 
          :key="index"
        >
          <div class="result-header">
            <h3>{{ result.name }}</h3>
            <span class="result-status" :class="result.status">{{ result.status }}</span>
          </div>
          <div class="result-details">
            <p>{{ result.description }}</p>
            <div class="result-meta">
              <span>创建时间: {{ formatDate(result.createdAt) }}</span>
              <span v-if="result.size">大小: {{ formatSize(result.size) }}</span>
            </div>
          </div>
          <div class="result-actions">
            <button @click="viewResultOnMap(result)">在地图上查看</button>
            <button @click="downloadResult(result)">下载</button>
            <button @click="deleteResult(index)" class="danger">删除</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'

// 数据接口定义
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

interface AnalysisResult {
  id: string
  name: string
  description: string
  status: '完成' | '处理中' | '失败'
  createdAt: string
  size?: number
  type: string
}

// 响应式数据
const currentTool = ref('')
const datasets = ref<Dataset[]>([])
const analysisResults = ref<AnalysisResult[]>([])

// 分析参数
const bufferParams = reactive({
  sourceDataset: '',
  distance: 1000,
  outputName: ''
})

const overlayParams = reactive({
  firstDataset: '',
  secondDataset: '',
  outputName: '',
  operation: 'intersection' // intersection, union, difference
})

const nearestParams = reactive({
  targetDataset: '',
  referenceDataset: '',
  maxDistance: 1000,
  outputName: ''
})

const measureMode = ref('distance')
const measurementResult = ref('')

// 方法
const setCurrentTool = (tool: string) => {
  currentTool.value = tool
  // 设置叠加操作类型
  if (['intersection', 'union', 'difference'].includes(tool)) {
    overlayParams.operation = tool
  }
}

const getOverlayTitle = () => {
  switch (overlayParams.operation) {
    case 'intersection': return '交集分析'
    case 'union': return '并集分析'
    case 'difference': return '差集分析'
    default: return '叠加分析'
  }
}

const setMeasureMode = (mode: string) => {
  measureMode.value = mode
}

const resetBufferParams = () => {
  bufferParams.sourceDataset = ''
  bufferParams.distance = 1000
  bufferParams.outputName = ''
}

const resetOverlayParams = () => {
  overlayParams.firstDataset = ''
  overlayParams.secondDataset = ''
  overlayParams.outputName = ''
}

const resetNearestParams = () => {
  nearestParams.targetDataset = ''
  nearestParams.referenceDataset = ''
  nearestParams.maxDistance = 1000
  nearestParams.outputName = ''
}

const performBufferAnalysis = () => {
  if (!bufferParams.sourceDataset || !bufferParams.outputName) {
    alert('请填写所有必填字段')
    return
  }
  
  // 模拟执行分析
  console.log('执行缓冲区分析:', bufferParams)
  
  // 添加到结果列表
  analysisResults.value.push({
    id: Date.now().toString(),
    name: bufferParams.outputName,
    description: `对 ${getDatasetName(bufferParams.sourceDataset)} 进行 ${bufferParams.distance} 米缓冲区分析`,
    status: '处理中',
    createdAt: new Date().toISOString(),
    type: 'buffer'
  })
  
  // 模拟分析完成
  setTimeout(() => {
    const result = analysisResults.value.find(r => r.name === bufferParams.outputName)
    if (result) {
      result.status = '完成'
      result.size = Math.floor(Math.random() * 1000) + 100 // 随机大小
    }
  }, 2000)
  
  resetBufferParams()
}

const performOverlayAnalysis = () => {
  if (!overlayParams.firstDataset || !overlayParams.secondDataset || !overlayParams.outputName) {
    alert('请填写所有必填字段')
    return
  }
  
  // 模拟执行分析
  console.log('执行叠加分析:', overlayParams)
  
  // 添加到结果列表
  const operationNames: Record<string, string> = {
    intersection: '交集',
    union: '并集',
    difference: '差集'
  }
  
  analysisResults.value.push({
    id: Date.now().toString(),
    name: overlayParams.outputName,
    description: `对 ${getDatasetName(overlayParams.firstDataset)} 和 ${getDatasetName(overlayParams.secondDataset)} 进行${operationNames[overlayParams.operation]}分析`,
    status: '处理中',
    createdAt: new Date().toISOString(),
    type: overlayParams.operation
  })
  
  // 模拟分析完成
  setTimeout(() => {
    const result = analysisResults.value.find(r => r.name === overlayParams.outputName)
    if (result) {
      result.status = '完成'
      result.size = Math.floor(Math.random() * 1000) + 100 // 随机大小
    }
  }, 2000)
  
  resetOverlayParams()
}

const performNearestAnalysis = () => {
  if (!nearestParams.targetDataset || !nearestParams.referenceDataset || !nearestParams.outputName) {
    alert('请填写所有必填字段')
    return
  }
  
  // 模拟执行分析
  console.log('执行最近邻分析:', nearestParams)
  
  // 添加到结果列表
  analysisResults.value.push({
    id: Date.now().toString(),
    name: nearestParams.outputName,
    description: `查找 ${getDatasetName(nearestParams.targetDataset)} 中要素相对于 ${getDatasetName(nearestParams.referenceDataset)} 的最近邻`,
    status: '处理中',
    createdAt: new Date().toISOString(),
    type: 'nearest'
  })
  
  // 模拟分析完成
  setTimeout(() => {
    const result = analysisResults.value.find(r => r.name === nearestParams.outputName)
    if (result) {
      result.status = '完成'
      result.size = Math.floor(Math.random() * 1000) + 100 // 随机大小
    }
  }, 2000)
  
  resetNearestParams()
}

const startMeasuring = () => {
  // 模拟开始测量
  console.log('开始测量:', measureMode.value)
  measurementResult.value = measureMode.value === 'distance' ? 
    '距离: 1250.5 米' : 
    measureMode.value === 'area' ? 
    '面积: 25600 平方米' : 
    '周长: 845.2 米'
}

const clearMeasurement = () => {
  measurementResult.value = ''
}

const viewResultOnMap = (result: AnalysisResult) => {
  console.log('在地图上查看结果:', result)
}

const downloadResult = (result: AnalysisResult) => {
  console.log('下载结果:', result)
}

const deleteResult = (index: number) => {
  if (confirm('确定要删除这个分析结果吗？')) {
    analysisResults.value.splice(index, 1)
  }
}

const getDatasetName = (id: string) => {
  const dataset = datasets.value.find(d => d.id.toString() === id)
  return dataset ? dataset.name : '未知数据集'
}

const formatDate = (dateString: string) => {
  return new Date(dateString).toLocaleDateString('zh-CN')
}

const formatSize = (size: number) => {
  if (size < 1024) return `${size} B`
  if (size < 1024 * 1024) return `${(size / 1024).toFixed(1)} KB`
  return `${(size / (1024 * 1024)).toFixed(1)} MB`
}

// 初始化数据
const initializeData = () => {
  // 模拟加载数据集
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
  
  // 模拟已有分析结果
  analysisResults.value = [
    {
      id: '1',
      name: '北京缓冲区分析结果',
      description: '对北京市行政区划进行1000米缓冲区分析',
      status: '完成',
      createdAt: '2023-06-15T14:30:00Z',
      size: 512000,
      type: 'buffer'
    },
    {
      id: '2',
      name: '上海地铁交集分析',
      description: '上海地铁线路与行政区划交集分析',
      status: '完成',
      createdAt: '2023-06-14T11:20:00Z',
      size: 256000,
      type: 'intersection'
    }
  ]
}

// 初始化
initializeData()
</script>

<style scoped>
.spatial-analysis {
  padding: 20px;
}

.analysis-tools {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.tool-card {
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 20px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  background: white;
}

.tool-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transform: translateY(-3px);
}

.tool-icon {
  font-size: 32px;
  margin-bottom: 15px;
}

.tool-card h3 {
  margin: 0 0 10px 0;
  color: #333;
}

.tool-card p {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.analysis-panel {
  background: white;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 30px;
}

.analysis-panel h2 {
  margin-top: 0;
  color: #333;
  border-bottom: 1px solid #eee;
  padding-bottom: 10px;
}

.panel-content {
  padding: 10px 0;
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
.form-group select {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
  box-sizing: border-box;
}

.measurement-controls {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.measurement-controls button {
  flex: 1;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  background: white;
  cursor: pointer;
  transition: all 0.3s;
}

.measurement-controls button.active {
  background: #0066cc;
  color: white;
  border-color: #0066cc;
}

.measurement-result {
  background: #e3f2fd;
  border: 1px solid #bbdefb;
  border-radius: 4px;
  padding: 15px;
  margin-bottom: 20px;
}

.measurement-result h3 {
  margin-top: 0;
  color: #1976d2;
}

.actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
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

.secondary-btn {
  background: #f5f5f5;
  color: #333;
  border: 1px solid #ddd;
  padding: 10px 20px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: background 0.3s;
}

.secondary-btn:hover {
  background: #e0e0e0;
}

.results-section h2 {
  color: #333;
  border-bottom: 1px solid #eee;
  padding-bottom: 10px;
}

.results-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.result-item {
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 16px;
  background: white;
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.result-header h3 {
  margin: 0;
  color: #333;
}

.result-status {
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: bold;
}

.result-status.完成 {
  background: #e8f5e9;
  color: #388e3c;
}

.result-status.处理中 {
  background: #fff3e0;
  color: #f57c00;
}

.result-status.失败 {
  background: #ffebee;
  color: #f44336;
}

.result-details p {
  color: #666;
  margin: 10px 0;
  font-size: 14px;
}

.result-meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #999;
}

.result-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #eee;
}

.result-actions button {
  padding: 6px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  background: white;
  cursor: pointer;
  font-size: 13px;
  transition: all 0.3s;
}

.result-actions button:hover {
  background: #f5f5f5;
}

.result-actions button.danger:hover {
  background: #ffebee;
  color: #f44336;
}
</style>