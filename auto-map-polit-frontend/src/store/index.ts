import { defineStore } from 'pinia'

// 定义状态接口
export interface AppState {
  sidebarCollapsed: boolean
  theme: 'light' | 'dark'
}

export interface UserState {
  token: string | null
  userInfo: any | null
}

export interface MapState {
  viewMode: '2d' | '3d'
  center: [number, number]
  zoom: number
  layers: MapLayer[]
  activeBaseLayer: string | null
  measureToolActive: boolean
  selectToolActive: boolean
  drawToolActive: boolean
  drawMode: 'point' | 'line' | 'polygon'
  timeDimension: string | null
}

export interface MapLayer {
  id: string
  name: string
  type: 'base' | 'overlay'
  visible: boolean
  opacity: number
  timeDimension?: boolean
}

// 初始状态
const initialAppState: AppState = {
  sidebarCollapsed: false,
  theme: 'light'
}

const initialUserState: UserState = {
  token: localStorage.getItem('token'),
  userInfo: null
}

const initialMapState: MapState = {
  viewMode: '2d',
  center: [116.3974, 39.9093], // 默认北京坐标
  zoom: 10,
  layers: [
    {
      id: 'osm',
      name: 'OpenStreetMap',
      type: 'base',
      visible: true,
      opacity: 1
    },
    {
      id: 'satellite',
      name: '卫星影像',
      type: 'base',
      visible: false,
      opacity: 1
    },
    {
      id: 'districts',
      name: '行政区划',
      type: 'overlay',
      visible: true,
      opacity: 0.8
    },
    {
      id: 'roads',
      name: '道路网',
      type: 'overlay',
      visible: true,
      opacity: 0.9
    },
    {
      id: 'poi',
      name: '兴趣点',
      type: 'overlay',
      visible: false,
      opacity: 1,
      timeDimension: true
    }
  ],
  activeBaseLayer: 'osm',
  measureToolActive: false,
  selectToolActive: false,
  drawToolActive: false,
  drawMode: 'point',
  timeDimension: null
}

// 定义store
export const useAppStore = defineStore('app', {
  state: (): AppState => ({ ...initialAppState }),
  getters: {
    isDarkTheme: (state) => state.theme === 'dark'
  },
  actions: {
    toggleSidebar() {
      this.sidebarCollapsed = !this.sidebarCollapsed
    },
    setTheme(theme: 'light' | 'dark') {
      this.theme = theme
      document.documentElement.setAttribute('data-theme', theme)
    }
  }
})

export const useUserStore = defineStore('user', {
  state: (): UserState => ({ ...initialUserState }),
  getters: {
    isAuthenticated: (state) => !!state.token
  },
  actions: {
    setToken(token: string) {
      this.token = token
      localStorage.setItem('token', token)
    },
    clearAuth() {
      this.token = null
      this.userInfo = null
      localStorage.removeItem('token')
    }
  }
})

export const useMapStore = defineStore('map', {
  state: (): MapState => ({ ...initialMapState }),
  getters: {
    visibleLayers: (state) => state.layers.filter(layer => layer.visible)
  },
  actions: {
    setViewMode(mode: '2d' | '3d') {
      this.viewMode = mode
    },
    setCenter(center: [number, number]) {
      this.center = center
    },
    setZoom(zoom: number) {
      this.zoom = zoom
    },
    zoomIn() {
      this.zoom = Math.min(this.zoom + 1, 18)
    },
    zoomOut() {
      this.zoom = Math.max(this.zoom - 1, 1)
    },
    resetView() {
      this.center = [116.3974, 39.9093]
      this.zoom = 10
    },
    setActiveBaseLayer(layerId: string) {
      this.activeBaseLayer = layerId
      // 隐藏其他基础图层
      this.layers.forEach(layer => {
        if (layer.type === 'base') {
          layer.visible = layer.id === layerId
        }
      })
    },
    toggleLayerVisibility(layerId: string, visible: boolean) {
      const layer = this.layers.find(l => l.id === layerId)
      if (layer) {
        layer.visible = visible
      }
    },
    setLayerOpacity(layerId: string, opacity: number) {
      const layer = this.layers.find(l => l.id === layerId)
      if (layer) {
        layer.opacity = opacity
      }
    },
    setMeasureToolActive(active: boolean) {
      this.measureToolActive = active
    },
    setSelectToolActive(active: boolean) {
      this.selectToolActive = active
    },
    setDrawToolActive(active: boolean) {
      this.drawToolActive = active
    },
    setDrawMode(mode: 'point' | 'line' | 'polygon') {
      this.drawMode = mode
    },
    setTimeDimension(time: string) {
      this.timeDimension = time
    }
  }
})