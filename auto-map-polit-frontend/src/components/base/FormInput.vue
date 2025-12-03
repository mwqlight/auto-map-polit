<template>
  <div class="form-group" :class="{ 'form-group-inline': inline }">
    <label 
      v-if="label" 
      :for="inputId" 
      class="form-label"
      :class="{ required: required }"
    >
      {{ label }}
    </label>
    <div class="form-control-wrapper">
      <!-- 输入框 -->
      <input
        v-if="type !== 'textarea' && type !== 'select'"
        :id="inputId"
        :type="type"
        :value="modelValue"
        @input="handleInput"
        @blur="handleBlur"
        :placeholder="placeholder"
        :disabled="disabled"
        :readonly="readonly"
        :class="inputClasses"
        v-bind="$attrs"
      />
      
      <!-- 文本域 -->
      <textarea
        v-else-if="type === 'textarea'"
        :id="inputId"
        :value="modelValue"
        @input="handleInput"
        @blur="handleBlur"
        :placeholder="placeholder"
        :disabled="disabled"
        :readonly="readonly"
        :rows="rows"
        :class="inputClasses"
        v-bind="$attrs"
      ></textarea>
      
      <!-- 下拉选择 -->
      <select
        v-else-if="type === 'select'"
        :id="inputId"
        :value="modelValue"
        @input="handleInput"
        @blur="handleBlur"
        :disabled="disabled"
        :class="inputClasses"
        v-bind="$attrs"
      >
        <option v-if="placeholder" value="" disabled selected>{{ placeholder }}</option>
        <option 
          v-for="option in options" 
          :key="option.value" 
          :value="option.value"
        >
          {{ option.label }}
        </option>
      </select>
      
      <!-- 错误信息 -->
      <div v-if="errorMessage" class="form-error">
        {{ errorMessage }}
      </div>
      
      <!-- 描述信息 -->
      <div v-if="description" class="form-description">
        {{ description }}
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'

// 定义选项接口
interface SelectOption {
  value: string | number
  label: string
}

// 定义属性
interface Props {
  modelValue?: string | number
  type?: 'text' | 'password' | 'email' | 'number' | 'tel' | 'url' | 'textarea' | 'select'
  label?: string
  placeholder?: string
  disabled?: boolean
  readonly?: boolean
  required?: boolean
  inline?: boolean
  rows?: number
  options?: SelectOption[]
  errorMessage?: string
  description?: string
  validation?: (value: string | number) => string | boolean
}

const props = withDefaults(defineProps<Props>(), {
  modelValue: '',
  type: 'text',
  placeholder: '',
  disabled: false,
  readonly: false,
  required: false,
  inline: false,
  rows: 3,
  options: () => [],
  errorMessage: '',
  description: '',
  validation: () => true
})

// 定义事件
const emit = defineEmits<{
  (e: 'update:modelValue', value: string | number): void
  (e: 'blur', value: string | number): void
}>()

// 响应式数据
const inputId = ref('')
const isFocused = ref(false)

// 计算属性
const inputClasses = computed(() => {
  return {
    'form-control': true,
    'form-control-error': props.errorMessage,
    'form-control-disabled': props.disabled,
    'form-control-readonly': props.readonly
  }
})

// 方法
const handleInput = (event: Event) => {
  const target = event.target as HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement
  emit('update:modelValue', target.value)
}

const handleBlur = (event: Event) => {
  const target = event.target as HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement
  emit('blur', target.value)
  
  // 如果提供了验证函数，则执行验证
  if (props.validation) {
    const validationResult = props.validation(target.value)
    // 在实际应用中，您可能想要在这里处理验证结果
  }
}

// 生成唯一的ID
onMounted(() => {
  inputId.value = `form-input-${Math.random().toString(36).substr(2, 9)}`
})
</script>

<style scoped>
.form-group {
  margin-bottom: 20px;
  display: flex;
  flex-direction: column;
}

.form-group-inline {
  flex-direction: row;
  align-items: center;
}

.form-group-inline .form-label {
  margin-bottom: 0;
  margin-right: 15px;
  min-width: 100px;
}

.form-label {
  margin-bottom: 5px;
  font-weight: 500;
  color: #333;
  display: block;
}

.form-label.required::after {
  content: "*";
  color: #f44336;
  margin-left: 4px;
}

.form-control-wrapper {
  flex: 1;
}

.form-control {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
  transition: all 0.2s;
  background-color: white;
}

.form-control:focus {
  outline: none;
  border-color: #007bff;
  box-shadow: 0 0 0 3px rgba(0, 123, 255, 0.1);
}

.form-control-error {
  border-color: #f44336;
}

.form-control-error:focus {
  border-color: #f44336;
  box-shadow: 0 0 0 3px rgba(244, 67, 54, 0.1);
}

.form-control-disabled {
  background-color: #f5f5f5;
  cursor: not-allowed;
}

.form-control-readonly {
  background-color: #f9f9f9;
}

.form-control::placeholder {
  color: #999;
}

textarea.form-control {
  resize: vertical;
  min-height: 80px;
}

select.form-control {
  appearance: none;
  background-image: url("data:image/svg+xml;charset=UTF-8,%3csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='2' stroke-linecap='round' stroke-linejoin='round'%3e%3cpolyline points='6 9 12 15 18 9'%3e%3c/polyline%3e%3c/svg%3e");
  background-repeat: no-repeat;
  background-position: right 12px center;
  background-size: 16px;
  padding-right: 40px;
}

.form-error {
  color: #f44336;
  font-size: 12px;
  margin-top: 5px;
}

.form-description {
  color: #666;
  font-size: 12px;
  margin-top: 5px;
}
</style>