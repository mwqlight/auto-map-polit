// API请求组合式函数
import { ref } from 'vue'
import type { Ref } from 'vue'
import apiService from '@/api'

// 泛型响应类型
interface UseApiReturn<T> {
  data: Ref<T | null>
  loading: Ref<boolean>
  error: Ref<string | null>
  execute: () => Promise<void>
}

/**
 * 通用API请求组合式函数
 * @param apiFunction API函数
 * @param params 请求参数
 * @returns 包含数据、加载状态和错误信息的响应式对象
 */
export const useApi = <T>(
  apiFunction: (...args: any[]) => Promise<any>,
  params?: any[]
): UseApiReturn<T> => {
  const data = ref<T | null>(null) as Ref<T | null>
  const loading = ref<boolean>(false)
  const error = ref<string | null>(null)

  const execute = async (): Promise<void> => {
    loading.value = true
    error.value = null
    
    try {
      const result = await apiFunction(...(params || []))
      // 假设API响应格式为 { code: number, data: T, message: string }
      if (result.code === 200) {
        data.value = result.data
      } else {
        error.value = result.message || '请求失败'
      }
    } catch (err: any) {
      error.value = err.message || '网络错误'
    } finally {
      loading.value = false
    }
  }

  return {
    data,
    loading,
    error,
    execute
  }
}

/**
 * 数据集相关API组合式函数
 */
export const useDatasets = () => {
  const { data, loading, error, execute } = useApi<any[]> (
    apiService.datasets.getAll
  )
  
  const datasets = data as Ref<any[] | null>
  
  return {
    datasets,
    loading,
    error,
    fetchDatasets: execute
  }
}

/**
 * 空间分析API组合式函数
 */
export const useSpatialAnalysis = () => {
  const bufferAnalysis = async (params: any) => {
    const { data, loading, error } = useApi<any>(
      apiService.spatialAnalysis.buffer,
      [params]
    )
    
    await data.value // 等待分析完成
    return { data, loading, error }
  }
  
  const intersectionAnalysis = async (params: any) => {
    const { data, loading, error } = useApi<any>(
      apiService.spatialAnalysis.intersection,
      [params]
    )
    
    await data.value // 等待分析完成
    return { data, loading, error }
  }
  
  return {
    bufferAnalysis,
    intersectionAnalysis
  }
}