// 地图状态组合式函数
import { ref, computed } from 'vue'
import { useMapStore } from '@/store'

/**
 * 地图视图状态组合式函数
 */
export const useMapState = () => {
  const store = useMapStore()
  
  // 响应式数据
  const mapViewState = ref({
    longitude: 116.3974,
    latitude: 39.9093,
    height: 100000,
    zoomLevel: 10
  })
  
  const mapLayers = ref(store.layers)
  
  // 计算属性
  const visibleLayers = computed(() => {
    return mapLayers.value.filter(layer => layer.visible)
  })
  
  // 方法
  const toggleLayerVisibility = (layerId: string) => {
    const layer = mapLayers.value.find(l => l.id === layerId)
    if (layer) {
      layer.visible = !layer.visible
      store.toggleLayerVisibility(layerId, layer.visible)
    }
  }
  
  const updateLayerOpacity = (layerId: string, opacity: number) => {
    const layer = mapLayers.value.find(l => l.id === layerId)
    if (layer) {
      layer.opacity = opacity
      store.setLayerOpacity(layerId, opacity)
    }
  }
  
  const setMapView = (view: '2d' | '3d') => {
    store.setViewMode(view)
  }
  
  const setZoom = (newZoom: number) => {
    store.setZoom(newZoom)
  }
  
  const setCenter = (newCenter: [number, number]) => {
    store.setCenter(newCenter)
  }
  
  const resetView = () => {
    store.resetView()
  }
  
  return {
    mapViewState,
    mapLayers,
    visibleLayers,
    toggleLayerVisibility,
    updateLayerOpacity,
    setMapView,
    setZoom,
    setCenter,
    resetView
  }
}