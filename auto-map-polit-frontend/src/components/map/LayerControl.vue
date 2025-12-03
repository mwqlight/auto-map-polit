<template>
  <div class="layer-control">
    <div class="control-header">
      <h3>图层控制</h3>
      <button @click="toggleExpanded" class="expand-toggle">
        {{ isExpanded ? '收起' : '展开' }}
      </button>
    </div>
    
    <div v-show="isExpanded" class="control-content">
      <!-- 基础图层 -->
      <div class="layer-group">
        <h4>基础图层</h4>
        <div 
          v-for="layer in baseLayers" 
          :key="layer.id" 
          class="layer-item"
          :class="{ active: layer.visible }"
        >
          <input 
            type="radio" 
            :id="`base-${layer.id}`" 
            :value="layer.id" 
            v-model="activeBaseLayer" 
            @change="switchBaseLayer(layer.id)"
          />
          <label :for="`base-${layer.id}`">{{ layer.name }}</label>
          <div class="layer-opacity" v-if="layer.visible">
            <span>透明度:</span>
            <input 
              type="range" 
              min="0" 
              max="1" 
              step="0.1" 
              v-model="layer.opacity" 
              @input="updateLayerOpacity(layer)"
            />
            <span>{{ Math.round(layer.opacity * 100) }}%</span>
          </div>
        </div>
      </div>
      
      <!-- 叠加图层 -->
      <div class="layer-group">
        <h4>叠加图层</h4>
        <div 
          v-for="layer in overlayLayers" 
          :key="layer.id" 
          class="layer-item"
          :class="{ active: layer.visible }"
        >
          <input 
            type="checkbox" 
            :id="`overlay-${layer.id}`" 
            v-model="layer.visible" 
            @change="toggleOverlayLayer(layer)"
          />
          <label :for="`overlay-${layer.id}`">{{ layer.name }}</label>
          <div class="layer-opacity" v-if="layer.visible">
            <span>透明度:</span>
            <input 
              type="range" 
              min="0" 
              max="1" 
              step="0.1" 
              v-model="layer.opacity" 
              @input="updateLayerOpacity(layer)"
            />
            <span>{{ Math.round(layer.opacity * 100) }}%</span>
          </div>
        </div>
      </div>
      
      <!-- 时间维度 -->
      <div class="layer-group" v-if="timeEnabledLayers.length > 0">
        <h4>时间维度</h4>
        <div class="time-control">
          <label>时间:</label>
          <input 
            type="range" 
            min="0" 
            :max="timeSteps.length - 1" 
            v-model="currentTimeIndex" 
            @input="updateTimeDimension"
          />
          <div class="time-display">{{ currentTimeLabel }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useMapStore } from '@/store'

// 定义图层接口
interface MapLayer {
  id: string
  name: string
  type: 'base' | 'overlay'
  visible: boolean
  opacity: number
  timeDimension?: boolean
}

// 定义属性
interface Props {
  expanded?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  expanded: true
})

// 使用地图状态管理
const mapStore = useMapStore()

// 响应式数据
const isExpanded = ref(props.expanded)
const activeBaseLayer = ref('')
const currentTimeIndex = ref(0)

// 计算属性
const baseLayers = computed(() => {
  return mapStore.layers.filter(layer => layer.type === 'base')
})

const overlayLayers = computed(() => {
  return mapStore.layers.filter(layer => layer.type === 'overlay')
})

const timeEnabledLayers = computed(() => {
  return mapStore.layers.filter(layer => layer.timeDimension)
})

const timeSteps = computed(() => {
  // 在实际应用中，这应该从时间启用的图层中获取
  return [
    '2023-01', '2023-02', '2023-03', '2023-04', '2023-05',
    '2023-06', '2023-07', '2023-08', '2023-09', '2023-10',
    '2023-11', '2023-12'
  ]
})

const currentTimeLabel = computed(() => {
  return timeSteps.value[currentTimeIndex.value] || ''
})

// 方法
const toggleExpanded = () => {
  isExpanded.value = !isExpanded.value
}

const switchBaseLayer = (layerId: string) => {
  // 隐藏其他基础图层
  baseLayers.value.forEach(layer => {
    if (layer.id !== layerId) {
      layer.visible = false
    }
  })
  
  // 显示选中的基础图层
  const selectedLayer = baseLayers.value.find(layer => layer.id === layerId)
  if (selectedLayer) {
    selectedLayer.visible = true
    mapStore.setActiveBaseLayer(layerId)
  }
}

const toggleOverlayLayer = (layer: MapLayer) => {
  mapStore.toggleLayerVisibility(layer.id, layer.visible)
}

const updateLayerOpacity = (layer: MapLayer) => {
  mapStore.setLayerOpacity(layer.id, layer.opacity)
}

const updateTimeDimension = () => {
  const timeValue = timeSteps.value[currentTimeIndex.value]
  mapStore.setTimeDimension(timeValue)
}

// 初始化
onMounted(() => {
  // 设置默认激活的基础图层
  const defaultBaseLayer = baseLayers.value.find(layer => layer.visible)
  if (defaultBaseLayer) {
    activeBaseLayer.value = defaultBaseLayer.id
  }
})

// 监听图层变化
watch(() => mapStore.layers, () => {
  // 更新基础图层激活状态
  const visibleBaseLayer = baseLayers.value.find(layer => layer.visible)
  if (visibleBaseLayer) {
    activeBaseLayer.value = visibleBaseLayer.id
  }
}, { deep: true })
</script>

<style scoped>
.layer-control {
  background: white;
  border: 1px solid #ddd;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  max-width: 300px;
}

.control-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  border-bottom: 1px solid #eee;
}

.control-header h3 {
  margin: 0;
  font-size: 16px;
  color: #333;
}

.expand-toggle {
  background: none;
  border: none;
  color: #007bff;
  cursor: pointer;
  font-size: 14px;
}

.control-content {
  padding: 15px;
}

.layer-group {
  margin-bottom: 20px;
}

.layer-group:last-child {
  margin-bottom: 0;
}

.layer-group h4 {
  margin: 0 0 10px 0;
  font-size: 14px;
  color: #666;
  font-weight: 600;
}

.layer-item {
  display: flex;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid #f5f5f5;
}

.layer-item:last-child {
  border-bottom: none;
}

.layer-item.active label {
  font-weight: 500;
  color: #007bff;
}

.layer-item input[type="radio"],
.layer-item input[type="checkbox"] {
  margin-right: 10px;
}

.layer-item label {
  flex: 1;
  cursor: pointer;
  font-size: 14px;
  color: #333;
}

.layer-opacity {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 12px;
  color: #666;
}

.layer-opacity input[type="range"] {
  width: 80px;
}

.time-control {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.time-control label {
  font-size: 14px;
  color: #333;
}

.time-control input[type="range"] {
  width: 100%;
}

.time-display {
  text-align: center;
  font-size: 14px;
  font-weight: 500;
  color: #007bff;
}
</style>