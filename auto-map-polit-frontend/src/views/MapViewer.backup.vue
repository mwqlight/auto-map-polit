<template>
  <div class="map-viewer">
    <div class="map-header">
      <h1>地图浏览器</h1>
      <div class="map-controls">
        <button 
          :class="{ active: mapView === '2d' }" 
          @click="setMapView('2d')"
        >
          2D视图
        </button>
        <button 
          :class="{ active: mapView === '3d' }" 
          @click="setMapView('3d')"
        >
          3D视图
        </button>
        <button @click="toggleFullscreen">
          {{ fullscreen ? '退出全屏' : '全屏' }}
        </button>
      </div>
    </div>
    
    <div class="map-container" :class="{ fullscreen: fullscreen }">
      <QuantumMap 
        ref="mapComponent"
        :view-mode="mapView"
        :zoom="zoom"
        :center="mapCenter"
        @update:zoom="setZoom"
        @update:center="setCenter"
      />
    </div>
    
    <div class="map-toolbar">
      <div class="toolbar-group">
        <button title="放大" @click="zoomIn">+</button>
        <button title="缩小" @click="zoomOut">-</button>
        <button title="重置视图" @click="resetView">↺</button>
      </div>
      
      <div class="toolbar-group">
        <button title="测量工具" @click="activateMeasureTool">📏</button>
        <button title="选择工具" @click="activateSelectTool">↖</button>
        <button title="绘制工具" @click="activateDrawTool">✏</button>
      </div>
      
      <div class="toolbar-group">
        <select v-model="selectedBaseLayer">
          <option value="vector">矢量地图</option>
          <option value="satellite">卫星影像</option>
          <option value="terrain">地形图</option>
        </select>
      </div>
    </div>
    
    <div class="map-layers">
      <h3>图层控制</h3>
      <div class="layer-list">
        <div 
          class="layer-item" 
          v-for="layer in layers" 
          :key="layer.id"
        >
          <input 
            type="checkbox" 
            :id="'layer-' + layer.id"
            :checked="layer.visible"
            @change="toggleLayerVisibility(layer.id)"
          />
          <label :for="'layer-' + layer.id">{{ layer.name }}</label>
          <div class="layer-opacity">
            <span>透明度:</span>
            <input 
              type="range" 
              min="0" 
              max="100" 
              :value="layer.opacity * 100"
              @input="updateLayerOpacity(layer.id, $event)"
            />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useMainStore } from '@/store'
import QuantumMap from '@/components/map/QuantumMap.vue'

// Store
const store = useMainStore()

// 响应式数据
const mapComponent = ref<any>(null)
const selectedBaseLayer = ref('vector')
const layers = ref([
  { id: 1, name: '北京市行政区划', visible: true, opacity: 1.0 },
  { id: 2, name: '上海地铁线路', visible: true, opacity: 1.0 },
  { id: 3, name: '全国主要城市', visible: false, opacity: 1.0 }
])

// Computed
const mapView = computed(() => store.mapView)
const fullscreen = computed(() => store.fullscreen)
const zoom = computed(() => store.zoom)
const mapCenter = computed(() => store.mapCenter)

// Methods
const setMapView = (view: '2d' | '3d') => {
  store.setMapView(view)
}

const toggleFullscreen = () => {
  store.toggleFullscreen()
}

const zoomIn = () => {
  store.setZoom(store.zoom + 1)
}

const zoomOut = () => {
  store.setZoom(store.zoom - 1)
}

const resetView = () => {
  store.resetMap()
}

const setZoom = (zoom: number) => {
  store.setZoom(zoom)
}

const setCenter = (center: [number, number]) => {
  store.setCenter(center)
}

const activateMeasureTool = () => {
  console.log('激活测量工具')
}

const activateSelectTool = () => {
  console.log('激活选择工具')
}

const activateDrawTool = () => {
  console.log('激活绘制工具')
}

const toggleLayerVisibility = (layerId: number) => {
  const layer = layers.value.find(l => l.id === layerId)
  if (layer) {
    layer.visible = !layer.visible
  }
}

const updateLayerOpacity = (layerId: number, event: Event) => {
  const target = event.target as HTMLInputElement
  const opacity = parseInt(target.value) / 100
  const layer = layers.value.find(l => l.id === layerId)
  if (layer) {
    layer.opacity = opacity
  }
}
</script>

<style scoped>
.map-viewer {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.map-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 20px;
  background: white;
  border-bottom: 1px solid #ddd;
}

.map-header h1 {
  margin: 0;
  color: #333;
}

.map-controls {
  display: flex;
  gap: 10px;
}

.map-controls button {
  padding: 8px 16px;
  border: 1px solid #ddd;
  border-radius: 4px;
  background: white;
  cursor: pointer;
  transition: all 0.3s;
}

.map-controls button.active {
  background: #0066cc;
  color: white;
  border-color: #0066cc;
}

.map-container {
  flex: 1;
  position: relative;
  background: #eee;
  transition: all 0.3s;
}

.map-container.fullscreen {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 1000;
}

.map-toolbar {
  position: absolute;
  top: 20px;
  left: 20px;
  z-index: 100;
  background: white;
  border-radius: 4px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  display: flex;
  gap: 10px;
  padding: 10px;
}

.toolbar-group {
  display: flex;
  gap: 5px;
}

.toolbar-group button {
  width: 40px;
  height: 40px;
  border: 1px solid #ddd;
  background: white;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.toolbar-group select {
  padding: 5px;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.map-layers {
  position: absolute;
  top: 20px;
  right: 20px;
  z-index: 100;
  background: white;
  border-radius: 4px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  padding: 15px;
  width: 250px;
}

.map-layers h3 {
  margin-top: 0;
  color: #333;
  border-bottom: 1px solid #eee;
  padding-bottom: 10px;
}

.layer-list {
  max-height: 300px;
  overflow-y: auto;
}

.layer-item {
  display: flex;
  flex-direction: column;
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
}

.layer-item:last-child {
  border-bottom: none;
}

.layer-item label {
  margin-bottom: 8px;
  font-weight: 500;
}

.layer-opacity {
  display: flex;
  align-items: center;
  gap: 10px;
}

.layer-opacity input[type="range"] {
  flex: 1;
}
</style>