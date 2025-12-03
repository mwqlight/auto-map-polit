<template>
  <div class="dashboard">
    <h1>量子地理信息中枢 - 仪表板</h1>
    
    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon">📊</div>
        <div class="stat-content">
          <h3>数据集总数</h3>
          <p class="stat-value">{{ stats.totalDatasets }}</p>
          <span class="stat-change positive">↑ 12% 较上周</span>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon">📈</div>
        <div class="stat-content">
          <h3>今日分析次数</h3>
          <p class="stat-value">{{ stats.todayAnalyses }}</p>
          <span class="stat-change positive">↑ 8% 较昨日</span>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon">💾</div>
        <div class="stat-content">
          <h3>存储使用量</h3>
          <p class="stat-value">{{ stats.storageUsed }} GB</p>
          <span class="stat-change negative">↓ 2% 较昨日</span>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon">👥</div>
        <div class="stat-content">
          <h3>在线用户数</h3>
          <p class="stat-value">{{ stats.onlineUsers }}</p>
          <span class="stat-change positive">↑ 5% 较昨日</span>
        </div>
      </div>
    </div>
    
    <!-- 图表区域 -->
    <div class="charts-container">
      <div class="chart-card">
        <h2>数据集类型分布</h2>
        <div class="chart-placeholder">
          <canvas ref="typeChart"></canvas>
        </div>
      </div>
      
      <div class="chart-card">
        <h2>本周分析趋势</h2>
        <div class="chart-placeholder">
          <canvas ref="trendChart"></canvas>
        </div>
      </div>
    </div>
    
    <!-- 最近活动 -->
    <div class="recent-activity">
      <h2>最近活动</h2>
      <div class="activity-list">
        <div 
          class="activity-item" 
          v-for="activity in recentActivities" 
          :key="activity.id"
        >
          <div class="activity-icon">{{ getActivityIcon(activity.type) }}</div>
          <div class="activity-content">
            <h3>{{ activity.title }}</h3>
            <p>{{ activity.description }}</p>
            <span class="activity-time">{{ formatTime(activity.time) }}</span>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 快捷操作 -->
    <div class="quick-actions">
      <h2>快捷操作</h2>
      <div class="actions-grid">
        <div class="action-card" @click="goToDataManagement">
          <div class="action-icon">📁</div>
          <h3>数据管理</h3>
          <p>上传、查看和管理GIS数据集</p>
        </div>
        
        <div class="action-card" @click="goToSpatialAnalysis">
          <div class="action-icon">🔍</div>
          <h3>空间分析</h3>
          <p>执行各种空间分析操作</p>
        </div>
        
        <div class="action-card" @click="goToMapViewer">
          <div class="action-icon">🗺️</div>
          <h3>地图浏览</h3>
          <p>查看和交互式探索地图数据</p>
        </div>
        
        <div class="action-card" @click="goToSettings">
          <div class="action-icon">⚙️</div>
          <h3>系统设置</h3>
          <p>配置系统参数和用户偏好</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'

// 活动接口定义
interface Activity {
  id: number
  title: string
  description: string
  type: 'upload' | 'analysis' | 'download' | 'user'
  time: string
}

// 响应式数据
const router = useRouter()
const stats = ref({
  totalDatasets: 128,
  todayAnalyses: 42,
  storageUsed: 256.5,
  onlineUsers: 24
})

const recentActivities = ref<Activity[]>([
  {
    id: 1,
    title: '新数据集上传',
    description: '用户上传了"北京市建筑物轮廓"数据集',
    type: 'upload',
    time: '2023-06-15T14:30:00Z'
  },
  {
    id: 2,
    title: '空间分析完成',
    description: '完成了"上海交通流量分析"任务',
    type: 'analysis',
    time: '2023-06-15T13:45:00Z'
  },
  {
    id: 3,
    title: '数据集下载',
    description: '用户下载了"全国水系分布"数据集',
    type: 'download',
    time: '2023-06-15T12:15:00Z'
  },
  {
    id: 4,
    title: '新用户注册',
    description: '新用户"张三"加入了平台',
    type: 'user',
    time: '2023-06-15T11:30:00Z'
  },
  {
    id: 5,
    title: '缓冲区分析',
    description: '执行了"城市绿地缓冲区分析"任务',
    type: 'analysis',
    time: '2023-06-15T10:20:00Z'
  }
])

// 图表引用
const typeChart = ref<HTMLCanvasElement | null>(null)
const trendChart = ref<HTMLCanvasElement | null>(null)

// 方法
const getActivityIcon = (type: string) => {
  const icons: Record<string, string> = {
    upload: '📤',
    analysis: '🧮',
    download: '📥',
    user: '👤'
  }
  return icons[type] || '📋'
}

const formatTime = (timeString: string) => {
  const date = new Date(timeString)
  return date.toLocaleTimeString('zh-CN', { 
    hour: '2-digit', 
    minute: '2-digit' 
  })
}

const goToDataManagement = () => {
  router.push('/data-management')
}

const goToSpatialAnalysis = () => {
  router.push('/spatial-analysis')
}

const goToMapViewer = () => {
  router.push('/map-viewer')
}

const goToSettings = () => {
  router.push('/settings')
}

// 初始化图表
const initCharts = () => {
  // 这里应该使用实际的图表库（如Chart.js）来绘制图表
  // 由于这是一个演示，我们只是模拟图表的创建
  console.log('初始化图表...')
  
  if (typeChart.value) {
    const ctx = typeChart.value.getContext('2d')
    if (ctx) {
      // 模拟绘制饼图
      ctx.fillStyle = '#4CAF50'
      ctx.fillRect(10, 10, 100, 100)
      ctx.fillStyle = '#2196F3'
      ctx.fillRect(120, 10, 100, 100)
      ctx.fillStyle = '#FF9800'
      ctx.fillRect(230, 10, 100, 100)
    }
  }
  
  if (trendChart.value) {
    const ctx = trendChart.value.getContext('2d')
    if (ctx) {
      // 模拟绘制折线图
      ctx.strokeStyle = '#2196F3'
      ctx.lineWidth = 2
      ctx.beginPath()
      ctx.moveTo(10, 100)
      ctx.lineTo(50, 80)
      ctx.lineTo(100, 90)
      ctx.lineTo(150, 60)
      ctx.lineTo(200, 70)
      ctx.lineTo(250, 50)
      ctx.stroke()
    }
  }
}

// 生命周期钩子
onMounted(() => {
  initCharts()
})
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  display: flex;
  align-items: center;
  background: white;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.stat-icon {
  font-size: 32px;
  margin-right: 15px;
}

.stat-content h3 {
  margin: 0 0 10px 0;
  color: #666;
  font-size: 16px;
}

.stat-value {
  margin: 0 0 10px 0;
  font-size: 28px;
  font-weight: bold;
  color: #333;
}

.stat-change {
  font-size: 14px;
}

.stat-change.positive {
  color: #4CAF50;
}

.stat-change.negative {
  color: #f44336;
}

.charts-container {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.chart-card {
  background: white;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.chart-card h2 {
  margin-top: 0;
  color: #333;
  border-bottom: 1px solid #eee;
  padding-bottom: 10px;
}

.chart-placeholder {
  height: 300px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f9f9f9;
  border-radius: 4px;
  margin-top: 15px;
}

.chart-placeholder canvas {
  max-width: 100%;
  max-height: 100%;
}

.recent-activity h2,
.quick-actions h2 {
  color: #333;
  border-bottom: 1px solid #eee;
  padding-bottom: 10px;
  margin-bottom: 20px;
}

.activity-list {
  background: white;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 30px;
}

.activity-item {
  display: flex;
  padding: 15px 0;
  border-bottom: 1px solid #f0f0f0;
}

.activity-item:last-child {
  border-bottom: none;
}

.activity-icon {
  font-size: 24px;
  margin-right: 15px;
  align-self: flex-start;
}

.activity-content {
  flex: 1;
}

.activity-content h3 {
  margin: 0 0 5px 0;
  color: #333;
}

.activity-content p {
  margin: 5px 0;
  color: #666;
  font-size: 14px;
}

.activity-time {
  font-size: 12px;
  color: #999;
}

.actions-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
}

.action-card {
  background: white;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 20px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.action-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.action-icon {
  font-size: 32px;
  margin-bottom: 15px;
}

.action-card h3 {
  margin: 0 0 10px 0;
  color: #333;
}

.action-card p {
  margin: 0;
  color: #666;
  font-size: 14px;
}
</style>