<template>
  <div class="map-toolbar">
    <!-- 视图控制 -->
    <div class="toolbar-group">
      <button 
        class="toolbar-btn" 
        :class="{ active: is2DView }"
        @click="switchTo2D"
        title="2D视图"
      >
        2D
      </button>
      <button 
        class="toolbar-btn" 
        :class="{ active: is3DView }"
        @click="switchTo3D"
        title="3D视图"
      >
        3D
      </button>
    </div>
    
    <!-- 地图操作 -->
    <div class="toolbar-group">
      <button 
        class="toolbar-btn" 
        @click="zoomIn"
        title="放大"
      >
        +
      </button>
      <button 
        class="toolbar-btn" 
        @click="zoomOut"
        title="缩小"
      >
        -
      </button>
      <button 
        class="toolbar-btn" 
        @click="resetView"
        title="重置视图"
      >
        ↻
      </button>
    </div>
    
    <!-- 测量工具 -->
    <div class="toolbar-group">
      <button 
        class="toolbar-btn" 
        :class="{ active: measureToolActive }"
        @click="toggleMeasureTool"
        title="测量"
      >
        📏
      </button>
    </div>
    
    <!-- 选择工具 -->
    <div class="toolbar-group">
      <button 
        class="toolbar-btn" 
        :class="{ active: selectToolActive }"
        @click="toggleSelectTool"
        title="选择"
      >
        ☝️
      </button>
    </div>
    
    <!-- 绘制工具 -->
    <div class="toolbar-group">
      <button 
        class="toolbar-btn" 
        :class="{ active: drawToolActive }"
        @click="toggleDrawTool"
        title="绘制"
      >
        ✏️
      </button>
      <div v-if="drawToolActive" class="draw-options">
        <button 
          class="draw-option" 
          :class="{ active: currentDrawMode === 'point' }"
          @click="setDrawMode('point')"
        >
          点
        </button>
        <button 
          class="draw-option" 
          :class="{ active: currentDrawMode === 'line' }"
          @click="setDrawMode('line')"
        >
          线
        </button>
        <button 
          class="draw-option" 
          :class="{ active: currentDrawMode === 'polygon' }"
          @click="setDrawMode('polygon')"
        >
          面
        </button>
      </div>
    </div>
    
    <!-- 全屏控制 -->
    <div class="toolbar-group">
      <button 
        class="toolbar-btn" 
        @click="toggleFullscreen"
        :title="isFullscreen ? '退出全屏' : '全屏'"
      >
        {{ isFullscreen ? '❐' : '□' }}
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useMapStore } from '@/store'

// 使用地图状态管理
const mapStore = useMapStore()

// 响应式数据
const isFullscreen = ref(false)
const measureToolActive = ref(false)
const selectToolActive = ref(false)
const drawToolActive = ref(false)
const currentDrawMode = ref<'point' | 'line' | 'polygon'>('point')

// 计算属性
const is2DView = computed(() => mapStore.viewMode === '2d')
const is3DView = computed(() => mapStore.viewMode === '3d')

// 方法
const switchTo2D = () => {
  mapStore.setViewMode('2d')
}

const switchTo3D = () => {
  mapStore.setViewMode('3d')
}

const zoomIn = () => {
  mapStore.zoomIn()
}

const zoomOut = () => {
  mapStore.zoomOut()
}

const resetView = () => {
  mapStore.resetView()
}

const toggleMeasureTool = () => {
  measureToolActive.value = !measureToolActive.value
  if (measureToolActive.value) {
    selectToolActive.value = false
    drawToolActive.value = false
  }
  mapStore.setMeasureToolActive(measureToolActive.value)
}

const toggleSelectTool = () => {
  selectToolActive.value = !selectToolActive.value
  if (selectToolActive.value) {
    measureToolActive.value = false
    drawToolActive.value = false
  }
  mapStore.setSelectToolActive(selectToolActive.value)
}

const toggleDrawTool = () => {
  drawToolActive.value = !drawToolActive.value
  if (drawToolActive.value) {
    measureToolActive.value = false
    selectToolActive.value = false
  }
  mapStore.setDrawToolActive(drawToolActive.value)
}

const setDrawMode = (mode: 'point' | 'line' | 'polygon') => {
  currentDrawMode.value = mode
  mapStore.setDrawMode(mode)
}

const toggleFullscreen = () => {
  const element = document.documentElement
  if (!isFullscreen.value) {
    if (element.requestFullscreen) {
      element.requestFullscreen()
    }
    isFullscreen.value = true
  } else {
    if (document.exitFullscreen) {
      document.exitFullscreen()
    }
    isFullscreen.value = false
  }
}

// 监听全屏变化
document.addEventListener('fullscreenchange', () => {
  isFullscreen.value = !!document.fullscreenElement
})
</script>

<style scoped>
.map-toolbar {
  display: flex;
  background: white;
  border: 1px solid #ddd;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  padding: 5px;
}

.toolbar-group {
  display: flex;
  align-items: center;
  margin-right: 10px;
  position: relative;
}

.toolbar-group:last-child {
  margin-right: 0;
}

.toolbar-btn {
  width: 36px;
  height: 36px;
  border: 1px solid #ddd;
  background: white;
  border-radius: 4px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  margin-right: 5px;
  transition: all 0.2s;
}

.toolbar-btn:last-child {
  margin-right: 0;
}

.toolbar-btn:hover {
  background: #f5f5f5;
}

.toolbar-btn.active {
  background: #007bff;
  color: white;
  border-color: #007bff;
}

.draw-options {
  position: absolute;
  top: 100%;
  left: 0;
  background: white;
  border: 1px solid #ddd;
  border-radius: 4px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  display: flex;
  margin-top: 5px;
  z-index: 100;
}

.draw-option {
  padding: 8px 12px;
  border: none;
  background: none;
  cursor: pointer;
  font-size: 14px;
  white-space: nowrap;
}

.draw-option:hover {
  background: #f5f5f5;
}

.draw-option.active {
  background: #007bff;
  color: white;
}
</style>