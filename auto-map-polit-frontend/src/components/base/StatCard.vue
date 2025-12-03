<template>
  <div class="stat-card" :class="{ clickable: clickable }" @click="handleClick">
    <div class="stat-icon" :style="{ backgroundColor: iconBgColor }">
      {{ icon }}
    </div>
    <div class="stat-content">
      <h3>{{ title }}</h3>
      <p class="stat-value">{{ formattedValue }}</p>
      <div class="stat-footer" v-if="changeValue || footerText">
        <span 
          v-if="changeValue" 
          class="stat-change" 
          :class="{ positive: changeValue > 0, negative: changeValue < 0 }"
        >
          {{ changePrefix }}{{ Math.abs(changeValue) }}{{ changeSuffix }}
        </span>
        <span v-if="footerText" class="stat-footer-text">{{ footerText }}</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'

// 定义属性
interface Props {
  title: string
  value: number | string
  icon: string
  iconBgColor?: string
  changeValue?: number
  changePrefix?: string
  changeSuffix?: string
  footerText?: string
  clickable?: boolean
  numberFormat?: 'decimal' | 'currency' | 'percent'
  currency?: string
}

const props = withDefaults(defineProps<Props>(), {
  iconBgColor: '#e3f2fd',
  changeValue: 0,
  changePrefix: '',
  changeSuffix: '%',
  footerText: '',
  clickable: false,
  numberFormat: 'decimal',
  currency: 'CNY'
})

// 定义事件
const emit = defineEmits<{
  (e: 'click'): void
}>()

// 计算属性
const formattedValue = computed(() => {
  if (typeof props.value === 'string') {
    return props.value
  }
  
  switch (props.numberFormat) {
    case 'currency':
      return new Intl.NumberFormat('zh-CN', {
        style: 'currency',
        currency: props.currency
      }).format(props.value)
    case 'percent':
      return new Intl.NumberFormat('zh-CN', {
        style: 'percent'
      }).format(props.value as number)
    default:
      return new Intl.NumberFormat('zh-CN').format(props.value as number)
  }
})

// 方法
const handleClick = () => {
  if (props.clickable) {
    emit('click')
  }
}
</script>

<style scoped>
.stat-card {
  display: flex;
  align-items: center;
  background: white;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  transition: all 0.3s;
}

.stat-card.clickable {
  cursor: pointer;
}

.stat-card.clickable:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  margin-right: 15px;
}

.stat-content {
  flex: 1;
}

.stat-content h3 {
  margin: 0 0 10px 0;
  color: #666;
  font-size: 16px;
}

.stat-value {
  margin: 0 0 10px 0;
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.stat-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-change {
  font-size: 14px;
  font-weight: 500;
}

.stat-change.positive {
  color: #4CAF50;
}

.stat-change.negative {
  color: #f44336;
}

.stat-footer-text {
  font-size: 12px;
  color: #999;
}
</style>