<template>
  <div class="gis-analyzer">
    <h3>GIS空间分析</h3>
    
    <!-- 分析类型选择 -->
    <div class="form-group">
      <label class="form-label">分析类型</label>
      <select v-model="analysisType" class="form-control" @change="resetAnalysis">
        <option value="">请选择分析类型</option>
        <option value="buffer">缓冲区分析</option>
        <option value="overlay">叠加分析</option>
        <option value="network">网络分析</option>
        <option value="terrain">地形分析</option>
      </select>
    </div>
    
    <!-- 缓冲区分析 -->
    <div v-if="analysisType === 'buffer'" class="analysis-section">
      <h4>缓冲区分析</h4>
      
      <!-- 输入数据源 -->
      <div class="form-group">
        <label class="form-label">输入图层</label>
        <select v-model="bufferParams.inputLayer" class="form-control">
          <option value="">请选择图层</option>
          <option v-for="layer in availableLayers" :key="layer.id" :value="layer.id">
            {{ layer.name }}
          </option>
        </select>
      </div>
      
      <!-- 缓冲距离 -->
      <div class="form-row">
        <div class="form-group">
          <label class="form-label">缓冲距离</label>
          <input 
            v-model.number="bufferParams.distance" 
            type="number" 
            class="form-control" 
            min="0"
            step="any"
          />
        </div>
        <div class="form-group">
          <label class="form-label">单位</label>
          <select v-model="bufferParams.unit" class="form-control">
            <option value="meters">米</option>
            <option value="kilometers">千米</option>
            <option value="degrees">度</option>
          </select>
        </div>
      </div>
      
      <!-- 输出设置 -->
      <div class="form-group">
        <label class="form-label">输出图层名称</label>
        <input 
          v-model="bufferParams.outputName" 
          type="text" 
          class="form-control" 
          placeholder="请输入输出图层名称"
        />
      </div>
    </div>
    
    <!-- 叠加分析 -->
    <div v-if="analysisType === 'overlay'" class="analysis-section">
      <h4>叠加分析</h4>
      
      <!-- 操作类型 -->
      <div class="form-group">
        <label class="form-label">操作类型</label>
        <select v-model="overlayParams.operation" class="form-control">
          <option value="intersection">交集</option>
          <option value="union">并集</option>
          <option value="difference">差集</option>
        </select>
      </div>
      
      <!-- 输入图层 -->
      <div class="form-row">
        <div class="form-group">
          <label class="form-label">图层A</label>
          <select v-model="overlayParams.layerA" class="form-control">
            <option value="">请选择图层</option>
            <option v-for="layer in availableLayers" :key="layer.id" :value="layer.id">
              {{ layer.name }}
            </option>
          </select>
        </div>
        <div class="form-group">
          <label class="form-label">图层B</label>
          <select v-model="overlayParams.layerB" class="form-control">
            <option value="">请选择图层</option>
            <option v-for="layer in availableLayers" :key="layer.id" :value="layer.id">
              {{ layer.name }}
            </option>
          </select>
        </div>
      </div>
      
      <!-- 输出设置 -->
      <div class="form-group">
        <label class="form-label">输出图层名称</label>
        <input 
          v-model="overlayParams.outputName" 
          type="text" 
          class="form-control" 
          placeholder="请输入输出图层名称"
        />
      </div>
    </div>
    
    <!-- 网络分析 -->
    <div v-if="analysisType === 'network'" class="analysis-section">
      <h4>网络分析</h4>
      
      <!-- 分析类型 -->
      <div class="form-group">
        <label class="form-label">网络分析类型</label>
        <select v-model="networkParams.type" class="form-control">
          <option value="shortestPath">最短路径</option>
          <option value="serviceArea">服务区分析</option>
          <option value="closestFacility">最近设施点</option>
        </select>
      </div>
      
      <!-- 网络数据 -->
      <div class="form-group">
        <label class="form-label">网络数据集</label>
        <select v-model="networkParams.networkLayer" class="form-control">
          <option value="">请选择网络图层</option>
          <option v-for="layer in networkLayers" :key="layer.id" :value="layer.id">
            {{ layer.name }}
          </option>
        </select>
      </div>
      
      <!-- 起点和终点 (最短路径) -->
      <div v-if="networkParams.type === 'shortestPath'" class="form-row">
        <div class="form-group">
          <label class="form-label">起点</label>
          <input 
            v-model="networkParams.startPoint" 
            type="text" 
            class="form-control" 
            placeholder="经度,纬度"
          />
        </div>
        <div class="form-group">
          <label class="form-label">终点</label>
          <input 
            v-model="networkParams.endPoint" 
            type="text" 
            class="form-control" 
            placeholder="经度,纬度"
          />
        </div>
      </div>
      
      <!-- 设施点和服务半径 (服务区分析) -->
      <div v-if="networkParams.type === 'serviceArea'" class="form-row">
        <div class="form-group">
          <label class="form-label">设施点</label>
          <input 
            v-model="networkParams.facilityPoint" 
            type="text" 
            class="form-control" 
            placeholder="经度,纬度"
          />
        </div>
        <div class="form-group">
          <label class="form-label">服务半径 (米)</label>
          <input 
            v-model.number="networkParams.serviceRadius" 
            type="number" 
            class="form-control" 
            min="0"
          />
        </div>
      </div>
      
      <!-- 设施点和需求点 (最近设施点) -->
      <div v-if="networkParams.type === 'closestFacility'">
        <div class="form-group">
          <label class="form-label">设施点</label>
          <textarea 
            v-model="networkParams.facilityPoints" 
            class="form-control" 
            rows="3" 
            placeholder="每行一个设施点: 经度,纬度"
          ></textarea>
        </div>
        <div class="form-group">
          <label class="form-label">需求点</label>
          <textarea 
            v-model="networkParams.demandPoints" 
            class="form-control" 
            rows="3" 
            placeholder="每行一个需求点: 经度,纬度"
          ></textarea>
        </div>
      </div>
    </div>
    
    <!-- 地形分析 -->
    <div v-if="analysisType === 'terrain'" class="analysis-section">
      <h4>地形分析</h4>
      
      <!-- DEM数据 -->
      <div class="form-group">
        <label class="form-label">DEM数据</label>
        <select v-model="terrainParams.demLayer" class="form-control">
          <option value="">请选择DEM图层</option>
          <option v-for="layer in demLayers" :key="layer.id" :value="layer.id">
            {{ layer.name }}
          </option>
        </select>
      </div>
      
      <!-- 分析类型 -->
      <div class="form-group">
        <label class="form-label">地形分析类型</label>
        <select v-model="terrainParams.analysisType" class="form-control">
          <option value="slope">坡度分析</option>
          <option value="aspect">坡向分析</option>
          <option value="hillshade">山体阴影</option>
          <option value="contour">等高线</option>
        </select>
      </div>
      
      <!-- 参数设置 -->
      <div v-if="terrainParams.analysisType === 'contour'" class="form-group">
        <label class="form-label">等高距 (米)</label>
        <input 
          v-model.number="terrainParams.contourInterval" 
          type="number" 
          class="form-control" 
          min="1"
          value="10"
        />
      </div>
      
      <!-- 输出设置 -->
      <div class="form-group">
        <label class="form-label">输出图层名称</label>
        <input 
          v-model="terrainParams.outputName" 
          type="text" 
          class="form-control" 
          placeholder="请输入输出图层名称"
        />
      </div>
    </div>
    
    <!-- 分析结果 -->
    <div v-if="analysisResult" class="analysis-result">
      <h4>分析结果</h4>
      <div class="result-info">
        <p><strong>状态:</strong> {{ analysisResult.status }}</p>
        <p><strong>耗时:</strong> {{ analysisResult.duration }} 秒</p>
        <p v-if="analysisResult.message"><strong>消息:</strong> {{ analysisResult.message }}</p>
      </div>
      <div v-if="analysisResult.data" class="result-data">
        <h5>结果数据</h5>
        <pre>{{ JSON.stringify(analysisResult.data, null, 2) }}</pre>
      </div>
    </div>
    
    <!-- 操作按钮 -->
    <div class="form-actions">
      <button 
        @click="resetAnalysis" 
        class="btn btn-secondary"
      >
        重置
      </button>
      <button 
        @click="runAnalysis" 
        class="btn btn-primary"
        :disabled="!canRunAnalysis"
        :class="{ loading: analyzing }"
      >
        <span v-if="analyzing" class="btn-loading-spinner"></span>
        {{ analyzing ? '分析中...' : '执行分析' }}
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, reactive } from 'vue'
import { useApi } from '@/composables/useApi'

// 使用API组合函数
const { runSpatialAnalysis } = useApi()

// 定义图层接口
interface GisLayer {
  id: string
  name: string
  type: string
}

// 定义分析结果接口
interface AnalysisResult {
  status: string
  duration: number
  message?: string
  data?: any
}

// 模拟可用图层数据
const availableLayers = ref<GisLayer[]>([
  { id: 'layer1', name: '行政区划', type: 'polygon' },
  { id: 'layer2', name: '道路网', type: 'line' },
  { id: 'layer3', name: '建筑物', type: 'polygon' },
  { id: 'layer4', name: '河流', type: 'line' },
  { id: 'layer5', name: '兴趣点', type: 'point' }
])

const networkLayers = ref<GisLayer[]>([
  { id: 'network1', name: '城市路网', type: 'network' },
  { id: 'network2', name: '高速公路网', type: 'network' }
])

const demLayers = ref<GisLayer[]>([
  { id: 'dem1', name: '30米分辨率DEM', type: 'raster' },
  { id: 'dem2', name: '10米分辨率DEM', type: 'raster' }
])

// 响应式数据
const analysisType = ref('')
const analyzing = ref(false)
const analysisResult = ref<AnalysisResult | null>(null)

// 分析参数
const bufferParams = reactive({
  inputLayer: '',
  distance: 100,
  unit: 'meters',
  outputName: ''
})

const overlayParams = reactive({
  operation: 'intersection',
  layerA: '',
  layerB: '',
  outputName: ''
})

const networkParams = reactive({
  type: 'shortestPath',
  networkLayer: '',
  startPoint: '',
  endPoint: '',
  facilityPoint: '',
  serviceRadius: 1000,
  facilityPoints: '',
  demandPoints: ''
})

const terrainParams = reactive({
  demLayer: '',
  analysisType: 'slope',
  contourInterval: 10,
  outputName: ''
})

// 计算属性
const canRunAnalysis = computed(() => {
  if (!analysisType.value) return false
  
  switch (analysisType.value) {
    case 'buffer':
      return bufferParams.inputLayer && bufferParams.distance > 0 && bufferParams.outputName
    case 'overlay':
      return overlayParams.layerA && overlayParams.layerB && overlayParams.outputName
    case 'network':
      if (networkParams.type === 'shortestPath') {
        return networkParams.networkLayer && networkParams.startPoint && networkParams.endPoint
      } else if (networkParams.type === 'serviceArea') {
        return networkParams.networkLayer && networkParams.facilityPoint && networkParams.serviceRadius > 0
      } else if (networkParams.type === 'closestFacility') {
        return networkParams.networkLayer && networkParams.facilityPoints && networkParams.demandPoints
      }
      return false
    case 'terrain':
      return terrainParams.demLayer && terrainParams.analysisType && terrainParams.outputName
    default:
      return false
  }
})

// 方法
const resetAnalysis = () => {
  analysisType.value = ''
  analysisResult.value = null
  
  // 重置各分析参数
  Object.assign(bufferParams, {
    inputLayer: '',
    distance: 100,
    unit: 'meters',
    outputName: ''
  })
  
  Object.assign(overlayParams, {
    operation: 'intersection',
    layerA: '',
    layerB: '',
    outputName: ''
  })
  
  Object.assign(networkParams, {
    type: 'shortestPath',
    networkLayer: '',
    startPoint: '',
    endPoint: '',
    facilityPoint: '',
    serviceRadius: 1000,
    facilityPoints: '',
    demandPoints: ''
  })
  
  Object.assign(terrainParams, {
    demLayer: '',
    analysisType: 'slope',
    contourInterval: 10,
    outputName: ''
  })
}

const runAnalysis = async () => {
  if (!canRunAnalysis.value) return
  
  analyzing.value = true
  analysisResult.value = null
  
  try {
    let params: any = {}
    
    switch (analysisType.value) {
      case 'buffer':
        params = {
          type: 'buffer',
          ...bufferParams
        }
        break
      case 'overlay':
        params = {
          type: 'overlay',
          ...overlayParams
        }
        break
      case 'network':
        params = {
          type: 'network',
          ...networkParams
        }
        break
      case 'terrain':
        params = {
          type: 'terrain',
          ...terrainParams
        }
        break
    }
    
    // 调用API执行分析
    const response = await runSpatialAnalysis(params)
    
    if (response.code === 200) {
      // 分析成功
      analysisResult.value = {
        status: '成功',
        duration: response.data.duration || 0,
        message: response.message,
        data: response.data.result
      }
    } else {
      // 分析失败
      analysisResult.value = {
        status: '失败',
        duration: 0,
        message: response.message
      }
    }
  } catch (error) {
    console.error('分析错误:', error)
    analysisResult.value = {
      status: '错误',
      duration: 0,
      message: '分析过程中发生错误'
    }
  } finally {
    analyzing.value = false
  }
}
</script>

<style scoped>
.gis-analyzer {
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

.analysis-section {
  margin: 20px 0;
  padding: 15px;
  border: 1px solid #eee;
  border-radius: 4px;
  background-color: #f9f9f9;
}

.analysis-section h4 {
  margin-top: 0;
  color: #333;
}

.analysis-result {
  margin: 20px 0;
  padding: 15px;
  border: 1px solid #eee;
  border-radius: 4px;
  background-color: #f0f8ff;
}

.result-info p {
  margin: 5px 0;
}

.result-data {
  margin-top: 15px;
}

.result-data h5 {
  margin-bottom: 10px;
  color: #333;
}

.result-data pre {
  background: #fff;
  border: 1px solid #ddd;
  border-radius: 4px;
  padding: 10px;
  max-height: 200px;
  overflow-y: auto;
  font-size: 12px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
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

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}
</style>