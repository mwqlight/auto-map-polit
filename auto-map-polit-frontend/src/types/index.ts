// 项目类型定义

// 用户相关类型
export interface User {
  id: number
  username: string
  email: string
  role: 'admin' | 'user' | 'guest'
  createdAt: string
  lastLoginAt: string
}

export interface LoginCredentials {
  username: string
  password: string
}

export interface RegisterData {
  username: string
  email: string
  password: string
}

// 数据集相关类型
export interface Dataset {
  id: number
  name: string
  description: string
  dataType: 'POINT' | 'LINE' | 'POLYGON' | 'RASTER' | 'OTHER'
  coordinateSystem: string
  recordCount: number
  fileSize: number
  createdAt: string
  updatedAt: string
  isActive: boolean
}

export interface DatasetVersion {
  id: number
  datasetId: number
  version: string
  description: string
  fileSize: number
  createdAt: string
  createdBy: number
}

// 空间分析相关类型
export interface BufferAnalysisParams {
  sourceDatasetId: number
  distance: number
  unit: 'meters' | 'kilometers'
  outputName: string
}

export interface OverlayAnalysisParams {
  firstDatasetId: number
  secondDatasetId: number
  operation: 'intersection' | 'union' | 'difference'
  outputName: string
}

export interface MeasurementParams {
  geometry: string // WKT格式的几何对象
  type: 'distance' | 'area' | 'perimeter'
}

export interface NearestAnalysisParams {
  targetDatasetId: number
  referenceDatasetId: number
  maxDistance: number
  unit: 'meters' | 'kilometers'
  outputName: string
}

// 地图相关类型
export interface MapViewState {
  viewMode: '2d' | '3d'
  zoom: number
  center: [number, number] // [longitude, latitude]
  rotation: number
  pitch: number
}

export interface Layer {
  id: number
  name: string
  type: 'vector' | 'raster' | 'geojson'
  source: string
  visible: boolean
  opacity: number
  minZoom?: number
  maxZoom?: number
}

// API响应类型
export interface ApiResponse<T> {
  code: number
  message: string
  data: T
  timestamp: number
}

export interface PaginatedResponse<T> {
  items: T[]
  total: number
  page: number
  pageSize: number
}

// 文件上传类型
export interface UploadProgress {
  loaded: number
  total: number
  percentage: number
}

// 错误类型
export interface ApiError {
  code: number
  message: string
  details?: any
}