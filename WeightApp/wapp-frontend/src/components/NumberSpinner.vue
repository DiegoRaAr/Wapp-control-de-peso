<script setup>
import { computed, ref, watch } from 'vue'

const props = defineProps({
  label: {
    type: String,
    default: 'Number Spinner'
  },
  min: {
    type: Number,
    default: 0
  },
  max: {
    type: Number,
    default: 500
  },
  step: {
    type: Number,
    default: 0.1
  },
  modelValue: {
    type: Number,
    default: null
  },
  defaultValue: {
    type: Number,
    default: 0
  },
  size: {
    type: String,
    default: 'normal'
  },
  error: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:modelValue'])

const initialValue = props.modelValue ?? props.defaultValue
const value = ref(initialValue)

watch(
  () => props.modelValue,
  (newValue) => {
    if (newValue !== null && newValue !== undefined) {
      value.value = newValue
    }
  }
)

watch(
  () => props.defaultValue,
  (newValue) => {
    if (props.modelValue === null || props.modelValue === undefined) {
      value.value = newValue
    }
  }
)

watch(value, (newValue) => {
  emit('update:modelValue', newValue)
})

const isSmall = computed(() => props.size === 'small')

const hasError = computed(() => props.error || value.value < props.min || value.value > props.max)

function decrease() {
  const next = Number((value.value - props.step).toFixed(2))
  value.value = next
}

function increase() {
  const next = Number((value.value + props.step).toFixed(2))
  value.value = next
}
</script>

<template>
  <div :class="['spinner', { small: isSmall, error: hasError }]">
    <span class="label">{{ label }}</span>
    <div class="controls">
      <button type="button" @click="decrease">-</button>
      <input v-model.number="value" type="number" :min="min" :max="max" :step="step" />
      <button type="button" @click="increase">+</button>
    </div>
  </div>
</template>

<style scoped>
.spinner {
  display: grid;
  gap: 0.45rem;
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 0.8rem;
  background: var(--input-bg);
  min-width: 220px;
}

.spinner.small {
  min-width: 180px;
  padding: 0.65rem;
}

.spinner.error {
  border-color: #c53030;
}

.label {
  font: 700 0.88rem/1.2 'Outfit', sans-serif;
  color: var(--text-main);
}

.controls {
  display: grid;
  grid-template-columns: 34px 1fr 34px;
  gap: 0.45rem;
}

button,
input {
  border: 1px solid var(--border-color);
  border-radius: 10px;
  background: var(--card-bg);
  color: var(--text-main);
  height: 34px;
}

button {
  cursor: pointer;
  font-weight: 700;
}

input {
  text-align: center;
  font: 600 0.9rem/1 'Manrope', sans-serif;
  -moz-appearance: textfield;
  appearance: textfield;
}

input::-webkit-outer-spin-button,
input::-webkit-inner-spin-button {
  -webkit-appearance: none;
  margin: 0;
}

.hint {
  margin: 0;
  color: var(--text-soft);
  font: 500 0.75rem/1.2 'Manrope', sans-serif;
}
</style>
