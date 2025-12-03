<template>
  <div class="quantum-table">
    <!-- 表格头部 -->
    <div class="table-header" v-if="title">
      <h3>{{ title }}</h3>
    </div>
    
    <!-- 表格工具栏 -->
    <div class="table-toolbar" v-if="showToolbar">
      <div class="toolbar-left">
        <slot name="toolbar-left"></slot>
      </div>
      <div class="toolbar-right">
        <input 
          v-if="searchable" 
          v-model="searchQuery" 
          type="text" 
          placeholder="搜索..." 
          class="search-input"
        />
        <button v-if="showRefresh" @click="handleRefresh" class="btn btn-secondary">
          刷新
        </button>
        <slot name="toolbar-right"></slot>
      </div>
    </div>
    
    <!-- 表格主体 -->
    <div class="table-container">
      <table>
        <thead>
          <tr>
            <th v-for="column in columns" :key="column.key" 
                :style="{ width: column.width }"
                @click="handleSort(column)"
                :class="{ sortable: column.sortable, sorted: isSortedBy(column.key) }">
              {{ column.title }}
              <span v-if="column.sortable" class="sort-indicator">
                <span :class="{ active: sortKey === column.key && sortOrder === 'asc' }">↑</span>
                <span :class="{ active: sortKey === column.key && sortOrder === 'desc' }">↓</span>
              </span>
            </th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="loading">
            <td :colspan="columns.length" class="table-message">
              加载中...
            </td>
          </tr>
          <tr v-else-if="error">
            <td :colspan="columns.length" class="table-message error">
              {{ error }}
              <button @click="handleRetry" class="btn btn-link">重试</button>
            </td>
          </tr>
          <tr v-else-if="filteredData.length === 0">
            <td :colspan="columns.length" class="table-message">
              暂无数据
            </td>
          </tr>
          <tr v-for="(row, index) in paginatedData" :key="getRowKey(row, index)">
            <td v-for="column in columns" :key="column.key">
              <slot 
                :name="`column-${column.key}`" 
                :row="row" 
                :value="getRowValue(row, column.key)" 
                :index="index"
              >
                {{ formatCellValue(getRowValue(row, column.key), column) }}
              </slot>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    
    <!-- 分页器 -->
    <div class="table-pagination" v-if="showPagination && !loading && filteredData.length > 0">
      <div class="pagination-info">
        显示第 {{ paginationStart }} 到 {{ paginationEnd }} 条，共 {{ filteredData.length }} 条
      </div>
      <div class="pagination-controls">
        <button 
          @click="currentPage = 1" 
          :disabled="currentPage === 1"
          class="btn btn-secondary"
        >
          首页
        </button>
        <button 
          @click="currentPage--" 
          :disabled="currentPage === 1"
          class="btn btn-secondary"
        >
          上一页
        </button>
        <span class="page-number">{{ currentPage }} / {{ totalPages }}</span>
        <button 
          @click="currentPage++" 
          :disabled="currentPage === totalPages"
          class="btn btn-secondary"
        >
          下一页
        </button>
        <button 
          @click="currentPage = totalPages" 
          :disabled="currentPage === totalPages"
          class="btn btn-secondary"
        >
          末页
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'

// 定义列配置接口
interface TableColumn {
  key: string
  title: string
  width?: string
  sortable?: boolean
  formatter?: (value: any) => string
}

// 定义属性
interface Props {
  title?: string
  data: any[]
  columns: TableColumn[]
  loading?: boolean
  error?: string | null
  searchable?: boolean
  showToolbar?: boolean
  showRefresh?: boolean
  showPagination?: boolean
  pageSize?: number
  rowKey?: string
}

const props = withDefaults(defineProps<Props>(), {
  title: '',
  loading: false,
  error: null,
  searchable: true,
  showToolbar: true,
  showRefresh: true,
  showPagination: true,
  pageSize: 10,
  rowKey: 'id'
})

// 定义事件
const emit = defineEmits<{
  (e: 'refresh'): void
  (e: 'sort', sortKey: string, sortOrder: 'asc' | 'desc'): void
}>()

// 响应式数据
const searchQuery = ref('')
const sortKey = ref('')
const sortOrder = ref<'asc' | 'desc'>('asc')
const currentPage = ref(1)

// 计算属性
const filteredData = computed(() => {
  if (!searchQuery.value) return props.data
  
  const query = searchQuery.value.toLowerCase()
  return props.data.filter(item => {
    return Object.values(item).some(value => 
      String(value).toLowerCase().includes(query)
    )
  })
})

const sortedData = computed(() => {
  if (!sortKey.value) return filteredData.value
  
  return [...filteredData.value].sort((a, b) => {
    const aValue = a[sortKey.value]
    const bValue = b[sortKey.value]
    
    if (aValue < bValue) {
      return sortOrder.value === 'asc' ? -1 : 1
    }
    if (aValue > bValue) {
      return sortOrder.value === 'asc' ? 1 : -1
    }
    return 0
  })
})

const paginatedData = computed(() => {
  if (!props.showPagination) return sortedData.value
  
  const start = (currentPage.value - 1) * props.pageSize
  const end = start + props.pageSize
  return sortedData.value.slice(start, end)
})

const totalPages = computed(() => {
  return Math.ceil(filteredData.value.length / props.pageSize)
})

const paginationStart = computed(() => {
  if (filteredData.value.length === 0) return 0
  return (currentPage.value - 1) * props.pageSize + 1
})

const paginationEnd = computed(() => {
  const end = currentPage.value * props.pageSize
  return end > filteredData.value.length ? filteredData.value.length : end
})

// 方法
const getRowValue = (row: any, key: string) => {
  return row[key]
}

const getRowKey = (row: any, index: number) => {
  return row[props.rowKey] || index
}

const formatCellValue = (value: any, column: TableColumn) => {
  if (column.formatter) {
    return column.formatter(value)
  }
  return value
}

const handleSort = (column: TableColumn) => {
  if (!column.sortable) return
  
  if (sortKey.value === column.key) {
    // 切换排序顺序
    sortOrder.value = sortOrder.value === 'asc' ? 'desc' : 'asc'
  } else {
    // 设置新的排序字段
    sortKey.value = column.key
    sortOrder.value = 'asc'
  }
  
  // 发出排序事件
  emit('sort', sortKey.value, sortOrder.value)
}

const isSortedBy = (key: string) => {
  return sortKey.value === key
}

const handleRefresh = () => {
  emit('refresh')
}

const handleRetry = () => {
  emit('refresh')
}

// 监听数据变化，重置当前页
watch(() => props.data, () => {
  currentPage.value = 1
})
</script>

<style scoped>
.quantum-table {
  background: white;
  border: 1px solid #ddd;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.table-header {
  padding: 20px 20px 0 20px;
}

.table-header h3 {
  margin: 0;
  color: #333;
}

.table-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #eee;
}

.toolbar-left,
.toolbar-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.search-input {
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
}

.table-container {
  overflow-x: auto;
}

table {
  width: 100%;
  border-collapse: collapse;
}

th {
  background-color: #f8f9fa;
  padding: 12px 15px;
  text-align: left;
  font-weight: 600;
  color: #555;
  border-bottom: 2px solid #dee2e6;
}

th.sortable {
  cursor: pointer;
  user-select: none;
  position: relative;
}

th.sorted {
  color: #007bff;
}

.sort-indicator {
  position: absolute;
  right: 5px;
  top: 50%;
  transform: translateY(-50%);
  display: flex;
  flex-direction: column;
  font-size: 12px;
  line-height: 1;
}

.sort-indicator span {
  opacity: 0.3;
}

.sort-indicator span.active {
  opacity: 1;
  color: #007bff;
}

td {
  padding: 12px 15px;
  border-bottom: 1px solid #eee;
  color: #333;
}

tr:hover td {
  background-color: #f8f9fa;
}

.table-message {
  text-align: center;
  padding: 40px 20px;
  color: #666;
}

.table-message.error {
  color: #f44336;
}

.btn {
  padding: 6px 12px;
  border: 1px solid transparent;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.2s;
}

.btn-secondary {
  background-color: #e9ecef;
  border-color: #ced4da;
  color: #495057;
}

.btn-secondary:hover:not(:disabled) {
  background-color: #dde2e6;
  border-color: #bbc2c9;
}

.btn-secondary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-link {
  background: none;
  border: none;
  color: #007bff;
  text-decoration: underline;
  padding: 0;
  margin-left: 10px;
}

.table-pagination {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-top: 1px solid #eee;
}

.pagination-info {
  color: #666;
  font-size: 14px;
}

.pagination-controls {
  display: flex;
  align-items: center;
  gap: 10px;
}

.page-number {
  font-weight: 500;
  color: #333;
}
</style>