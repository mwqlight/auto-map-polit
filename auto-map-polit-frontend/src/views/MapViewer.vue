<template>
  <div class="map-viewer-container">
    <!-- 顶部工具栏 -->
    <div class="toolbar-container">
      <MapToolbar />
    </div>
    
    <!-- 主要内容区域 -->
    <div class="main-content">
      <!-- 左侧控制面板 -->
      <div class="sidebar left-sidebar">
        <div class="panel-section">
          <h3>图层控制</h3>
          <LayerControl />
        </div>
        
        <div class="panel-section">
          <h3>GIS分析</h3>
          <GisAnalyzer />
        </div>
        
        <div class="panel-section">
          <h3>数据上传</h3>
          <GisDataUploader />
        </div>
      </div>
      
      <!-- 中间地图区域 -->
      <div class="map-container">
        <div id="cesiumContainer"></div>
        <div class="map-overlay-top-right">
          <div class="coordinates-display">
            经度: {{ mapViewState.longitude.toFixed(6) }} | 
            纬度: {{ mapViewState.latitude.toFixed(6) }} | 
            高度: {{ mapViewState.height.toFixed(2) }} 米
          </div>
        </div>
        <div class="map-overlay-bottom-left">
          <div class="zoom-level-display">
            缩放级别: {{ mapViewState.zoomLevel }}
          </div>
        </div>
      </div>
      
      <!-- 右侧信息面板 -->
      <div class="sidebar right-sidebar">
        <div class="panel-section">
          <h3>图层列表</h3>
          <div class="layer-list">
            <div 
              v-for="layer in mapLayers" 
              :key="layer.id" 
              class="layer-item"
              :class="{ active: layer.visible }"
            >
              <div class="layer-info">
                <span class="layer-name">{{ layer.name }}</span>
                <span class="layer-type">{{ layer.type }}</span>
              </div>
              <div class="layer-controls">
                <button 
                  @click="toggleLayerVisibility(layer.id)"
                  class="visibility-toggle"
                  :class="{ visible: layer.visible }"
                >
                  {{ layer.visible ? '隐藏' : '显示' }}
                </button>
              </div>
            </div>
          </div>
        </div>
        
        <div class="panel-section">
          <h3>统计信息</h3>
          <div class="stats-grid">
            <StatCard 
              title="总图层数" 
              :value="mapLayers.length" 
              icon="layers"
            />
            <StatCard 
              title="可见图层" 
              :value="visibleLayersCount" 
              icon="visibility"
            />
            <StatCard 
              title="当前缩放" 
              :value="mapViewState.zoomLevel" 
              icon="zoom_in"
            />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import MapToolbar from '@/components/map/MapToolbar.vue'
import LayerControl from '@/components/map/LayerControl.vue'
import GisAnalyzer from '@/components/gis/GisAnalyzer.vue'
import GisDataUploader from '@/components/gis/GisDataUploader.vue'
import StatCard from '@/components/base/StatCard.vue'
import { useMapState } from '@/composables/useMapState'
import * as Cesium from 'cesium'

// 使用地图状态组合式函数
const { mapViewState, mapLayers, toggleLayerVisibility } = useMapState()

// 计算可见图层数量
const visibleLayersCount = computed(() => {
  return mapLayers.value.filter(layer => layer.visible).length
})

// 初始化Cesium地图
let viewer: Cesium.Viewer | null = null

onMounted(() => {
  // 初始化Cesium Viewer
  viewer = new Cesium.Viewer('cesiumContainer', {
    terrainProvider: Cesium.createWorldTerrain(),
    animation: false,
    baseLayerPicker: false,
    fullscreenButton: false,
    vrButton: false,
    geocoder: false,
    homeButton: false,
    infoBox: false,
    sceneModePicker: true,
    selectionIndicator: false,
    timeline: false,
    navigationHelpButton: false,
    navigationInstructionsInitiallyVisible: false,
    scene3DOnly: false,
    shouldAnimate: true,
    skyAtmosphere: true,
    skyBox: true,
    imageryProvider: new Cesium.ArcGisMapServerImageryProvider({
      url: 'https://services.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer'
    })
  })
  
  // 设置初始视角
  viewer.camera.setView({
    destination: Cesium.Cartesian3.fromDegrees(
      mapViewState.longitude,
      mapViewState.latitude,
      mapViewState.height
    )
  })
  
  // 监听相机移动事件，更新地图状态
  viewer.camera.moveEnd.addEventListener(() => {
    const position = viewer?.camera.position
    if (position) {
      const cartographic = Cesium.Cartographic.fromCartesian(position)
      if (cartographic) {
        mapViewState.longitude = Cesium.Math.toDegrees(cartographic.longitude)
        mapViewState.latitude = Cesium.Math.toDegrees(cartographic.latitude)
        mapViewState.height = cartographic.height
        
        // 计算近似缩放级别
        const metersPerPixel = viewer?.camera.computeViewRectangle()?.computeWidth() || 0
        mapViewState.zoomLevel = Math.round(Math.log2(40075016.686 / metersPerPixel))
      }
    }
  })
})

onUnmounted(() => {
  // 清理Cesium Viewer
  if (viewer) {
    viewer.destroy()
    viewer = null
  }
})
</script>

<style scoped>
.map-viewer-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f5f5f5;
}

.toolbar-container {
  height: 60px;
  background: white;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  z-index: 100;
}

.main-content {
  flex: 1;
  display: flex;
  overflow: hidden;
}

.sidebar {
  width: 300px;
  background: white;
  box-shadow: 0 0 10px rgba(0,0,0,0.1);
  z-index: 10;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
}

.left-sidebar {
  border-right: 1px solid #eee;
}

.right-sidebar {
  border-left: 1px solid #eee;
}

.panel-section {
  padding: 20px;
  border-bottom: 1px solid #eee;
}

.panel-section h3 {
  margin-top: 0;
  margin-bottom: 15px;
  color: #333;
  font-size: 16px;
}

.map-container {
  flex: 1;
  position: relative;
}

#cesiumContainer {
  width: 100%;
  height: 100%;
}

.map-overlay-top-right {
  position: absolute;
  top: 20px;
  right: 20px;
  background: rgba(255, 255, 255, 0.8);
  padding: 8px 12px;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  font-size: 14px;
  color: #333;
}

.map-overlay-bottom-left {
  position: absolute;
  bottom: 20px;
  left: 20px;
  background: rgba(255, 255, 255, 0.8);
  padding: 8px 12px;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  font-size: 14px;
  color: #333;
}

.layer-list {
  max-height: 300px;
  overflow-y: auto;
}

.layer-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px;
  border-bottom: 1px solid #eee;
}

.layer-item:last-child {
  border-bottom: none;
}

.layer-item.active {
  background-color: #f0f8ff;
}

.layer-info {
  flex: 1;
}

.layer-name {
  display: block;
  font-weight: 500;
  margin-bottom: 4px;
}

.layer-type {
  font-size: 12px;
  color: #666;
}

.layer-controls {
  margin-left: 10px;
}

.visibility-toggle {
  padding: 4px 8px;
  border: 1px solid #ddd;
  border-radius: 4px;
  background: white;
  cursor: pointer;
  font-size: 12px;
}

.visibility-toggle.visible {
  background: #007bff;
  color: white;
  border-color: #007bff;
}

.stats-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 15px;
}
</style>