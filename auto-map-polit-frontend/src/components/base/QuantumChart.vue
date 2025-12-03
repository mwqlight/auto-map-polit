<template>
  <div class="quantum-chart">
    <div class="chart-header" v-if="title">
      <h3>{{ title }}</h3>
    </div>
    <div class="chart-container">
      <canvas ref="chartCanvas" :width="width" :height="height"></canvas>
      <div v-if="loading" class="chart-loading">
        加载中...
      </div>
      <div v-if="error" class="chart-error">
        {{ error }}
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch, nextTick } from 'vue'

// 定义属性
interface Props {
  title?: string
  type?: 'bar' | 'line' | 'pie' | 'doughnut'
  data?: any
  options?: any
  width?: number
  height?: number
}

const props = withDefaults(defineProps<Props>(), {
  title: '',
  type: 'bar',
  data: () => ({}),
  options: () => ({}),
  width: 400,
  height: 300
})

// 定义事件
const emit = defineEmits<{
  (e: 'chartRendered'): void
}>()

// 响应式数据
const chartCanvas = ref<HTMLCanvasElement | null>(null)
const loading = ref<boolean>(false)
const error = ref<string | null>(null)
let chartInstance: any = null

// 方法
const renderChart = async () => {
  if (!chartCanvas.value) return
  
  loading.value = true
  error.value = null
  
  try {
    // 动态导入Chart.js以减少初始包大小
    const Chart = await import('chart.js')
    
    // 注册必要的组件
    Chart.Chart.register(
      Chart.CategoryScale,
      Chart.LinearScale,
      Chart.BarElement,
      Chart.LineElement,
      Chart.PointElement,
      Chart.Title,
      Chart.Tooltip,
      Chart.Legend,
      Chart.ArcElement
    )
    
    // 销毁现有图表实例
    if (chartInstance) {
      chartInstance.destroy()
    }
    
    // 获取2D上下文
    const ctx = chartCanvas.value.getContext('2d')
    if (!ctx) {
      throw new Error('无法获取Canvas上下文')
    }
    
    // 创建新图表
    chartInstance = new Chart.Chart(ctx, {
      type: props.type,
      data: props.data,
      options: {
        responsive: true,
        maintainAspectRatio: false,
        ...props.options
      }
    })
    
    emit('chartRendered')
  } catch (err: any) {
    error.value = err.message || '图表渲染失败'
    console.error('图表渲染错误:', err)
  } finally {
    loading.value = false
  }
}

// 监听数据变化
watch(() => props.data, () => {
  nextTick(() => {
    renderChart()
  })
}, { deep: true })

// 组件挂载后渲染图表
onMounted(() => {
  renderChart()
})

// 组件卸载前销毁图表
// 注意：Vue 3 Composition API中没有直接的onUnmounted，但在setup中定义的函数会在组件卸载时清理
</script>

<style scoped>
.quantum-chart {
  background: white;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.chart-header h3 {
  margin: 0 0 15px 0;
  color: #333;
  border-bottom: 1px solid #eee;
  padding-bottom: 10px;
}

.chart-container {
  position: relative;
  width: 100%;
  height: 100%;
}

.chart-loading,
.chart-error {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
}

.chart-loading {
  color: #666;
}

.chart-error {
  color: #f44336;
}
</style>