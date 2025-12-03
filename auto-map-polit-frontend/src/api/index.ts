// API 配置和基础服务
const API_BASE_URL = 'http://localhost:8080/api/v1'

// 创建基础请求配置
const createRequestConfig = (method: string, data?: any) => {
  const config: RequestInit = {
    method,
    headers: {
      'Content-Type': 'application/json',
      // 在实际应用中，这里需要添加认证token
      // 'Authorization': `Bearer ${getToken()}`
    }
  }
  
  if (data) {
    config.body = JSON.stringify(data)
  }
  
  return config
}

// 基础请求函数
const request = async (endpoint: string, method: string = 'GET', data?: any) => {
  try {
    const url = `${API_BASE_URL}${endpoint}`
    const config = createRequestConfig(method, data)
    
    const response = await fetch(url, config)
    
    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`)
    }
    
    const result = await response.json()
    return result
  } catch (error) {
    console.error('API请求失败:', error)
    throw error
  }
}

// API 服务模块
export const apiService = {
  // 数据集相关API
  datasets: {
    // 获取所有数据集
    getAll: () => request('/datasets', 'GET'),
    
    // 根据ID获取数据集
    getById: (id: number) => request(`/datasets/${id}`, 'GET'),
    
    // 创建数据集
    create: (data: any) => request('/datasets', 'POST', data),
    
    // 更新数据集
    update: (id: number, data: any) => request(`/datasets/${id}`, 'PUT', data),
    
    // 删除数据集
    delete: (id: number) => request(`/datasets/${id}`, 'DELETE'),
    
    // 上传文件
    uploadFile: (formData: FormData) => {
      return fetch(`${API_BASE_URL}/datasets/upload`, {
        method: 'POST',
        // 注意：上传文件时不要设置Content-Type，让浏览器自动设置
        body: formData
      })
    }
  },
  
  // 空间分析相关API
  spatialAnalysis: {
    // 缓冲区分析
    buffer: (params: any) => request('/spatial-analysis/buffer', 'POST', params),
    
    // 叠加分析 - 交集
    intersection: (params: any) => request('/spatial-analysis/intersection', 'POST', params),
    
    // 叠加分析 - 并集
    union: (params: any) => request('/spatial-analysis/union', 'POST', params),
    
    // 叠加分析 - 差集
    difference: (params: any) => request('/spatial-analysis/difference', 'POST', params),
    
    // 测量
    measure: (params: any) => request('/spatial-analysis/measure', 'POST', params),
    
    // 最近邻分析
    nearest: (params: any) => request('/spatial-analysis/nearest', 'POST', params)
  },
  
  // 用户认证相关API
  auth: {
    // 登录
    login: (credentials: any) => request('/auth/login', 'POST', credentials),
    
    // 注册
    register: (userData: any) => request('/auth/register', 'POST', userData),
    
    // 登出
    logout: () => request('/auth/logout', 'POST'),
    
    // 获取当前用户信息
    getCurrentUser: () => request('/auth/me', 'GET')
  }
}

export default apiService