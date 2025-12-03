<template>
  <teleport to="body">
    <div v-if="visible" class="modal-overlay" @click="handleOverlayClick">
      <div class="modal-container" :class="[sizeClass, customClass]" @click.stop>
        <!-- 模态框头部 -->
        <div class="modal-header">
          <h3 v-if="title">{{ title }}</h3>
          <button 
            v-if="showClose" 
            @click="close" 
            class="modal-close-btn"
            aria-label="关闭"
          >
            ×
          </button>
        </div>
        
        <!-- 模态框内容 -->
        <div class="modal-body">
          <slot></slot>
        </div>
        
        <!-- 模态框底部 -->
        <div class="modal-footer" v-if="showFooter">
          <slot name="footer">
            <button 
              v-if="showCancel" 
              @click="handleCancel" 
              class="btn btn-secondary"
              :disabled="cancelDisabled"
            >
              {{ cancelText }}
            </button>
            <button 
              v-if="showConfirm" 
              @click="handleConfirm" 
              class="btn btn-primary"
              :disabled="confirmDisabled"
              :class="{ loading: confirmLoading }"
            >
              <span v-if="confirmLoading" class="btn-loading-spinner"></span>
              {{ confirmText }}
            </button>
          </slot>
        </div>
      </div>
    </div>
  </teleport>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted, onUnmounted } from 'vue'

// 定义属性
interface Props {
  visible?: boolean
  title?: string
  size?: 'small' | 'medium' | 'large' | 'fullscreen'
  showClose?: boolean
  showFooter?: boolean
  showCancel?: boolean
  showConfirm?: boolean
  cancelText?: string
  confirmText?: string
  cancelDisabled?: boolean
  confirmDisabled?: boolean
  confirmLoading?: boolean
  closeOnClickOverlay?: boolean
  customClass?: string
}

const props = withDefaults(defineProps<Props>(), {
  visible: false,
  title: '',
  size: 'medium',
  showClose: true,
  showFooter: true,
  showCancel: true,
  showConfirm: true,
  cancelText: '取消',
  confirmText: '确定',
  cancelDisabled: false,
  confirmDisabled: false,
  confirmLoading: false,
  closeOnClickOverlay: true,
  customClass: ''
})

// 定义事件
const emit = defineEmits<{
  (e: 'update:visible', visible: boolean): void
  (e: 'close'): void
  (e: 'cancel'): void
  (e: 'confirm'): void
}>()

// 计算属性
const sizeClass = computed(() => {
  return `modal-${props.size}`
})

// 方法
const close = () => {
  emit('update:visible', false)
  emit('close')
}

const handleCancel = () => {
  emit('cancel')
  close()
}

const handleConfirm = () => {
  emit('confirm')
}

const handleOverlayClick = () => {
  if (props.closeOnClickOverlay) {
    close()
  }
}

const handleEscPress = (event: KeyboardEvent) => {
  if (event.key === 'Escape' && props.visible) {
    close()
  }
}

// 监听可见性变化
watch(() => props.visible, (newVal) => {
  if (newVal) {
    // 模态框打开时阻止背景滚动
    document.body.style.overflow = 'hidden'
  } else {
    // 模态框关闭时恢复背景滚动
    document.body.style.overflow = ''
  }
})

// 组件挂载和卸载时的处理
onMounted(() => {
  document.addEventListener('keydown', handleEscPress)
})

onUnmounted(() => {
  document.removeEventListener('keydown', handleEscPress)
  // 确保在组件卸载时恢复背景滚动
  document.body.style.overflow = ''
})
</script>

<style scoped>
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
  animation: fadeIn 0.3s ease-out;
}

.modal-container {
  background: white;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  display: flex;
  flex-direction: column;
  max-height: 90vh;
  animation: slideIn 0.3s ease-out;
}

.modal-small {
  width: 400px;
}

.modal-medium {
  width: 600px;
}

.modal-large {
  width: 800px;
}

.modal-fullscreen {
  width: 95vw;
  height: 95vh;
}

.modal-header {
  padding: 20px;
  border-bottom: 1px solid #eee;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-header h3 {
  margin: 0;
  color: #333;
  font-size: 18px;
}

.modal-close-btn {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #999;
  padding: 0;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  transition: all 0.2s;
}

.modal-close-btn:hover {
  background-color: #f5f5f5;
  color: #333;
}

.modal-body {
  padding: 20px;
  overflow-y: auto;
  flex: 1;
}

.modal-footer {
  padding: 15px 20px;
  border-top: 1px solid #eee;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.btn {
  padding: 8px 16px;
  border: 1px solid transparent;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.2s;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.btn-primary {
  background-color: #007bff;
  color: white;
}

.btn-primary:hover:not(:disabled) {
  background-color: #0069d9;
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

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn.loading {
  position: relative;
  pointer-events: none;
}

.btn-loading-spinner {
  width: 16px;
  height: 16px;
  border: 2px solid transparent;
  border-top-color: currentColor;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-right: 8px;
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

@keyframes slideIn {
  from {
    transform: translateY(-50px);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .modal-small,
  .modal-medium,
  .modal-large {
    width: 95vw;
    margin: 0 10px;
  }
  
  .modal-header,
  .modal-body,
  .modal-footer {
    padding: 15px;
  }
}
</style>