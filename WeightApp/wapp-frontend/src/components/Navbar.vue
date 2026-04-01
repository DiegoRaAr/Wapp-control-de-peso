<script setup>
const props = defineProps({
  modelValue: {
    type: String,
    default: 'home'
  }
})

const emit = defineEmits(['update:modelValue'])

function select(tab) {
  emit('update:modelValue', tab)
}
</script>

<template>
  <nav class="bottom-nav" aria-label="Navegacion principal">
    <button :class="['nav-item', { active: props.modelValue === 'home' }]" type="button" @click="select('home')">
      <span class="icon" aria-hidden="true">&#8962;</span>
      <span class="label">Inicio</span>
    </button>

    <button :class="['nav-item', { active: props.modelValue === 'config' }]" type="button" @click="select('config')">
      <span class="icon" aria-hidden="true">&#9881;</span>
      <span class="label">Configuracion</span>
    </button>
  </nav>
</template>

<style scoped>
.bottom-nav {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0.6rem;
  margin-bottom: 1rem;
  border-bottom: 1px solid var(--border-color);
  padding-bottom: 0.8rem;
}

.nav-item {
  border: 1px solid var(--border-color);
  border-radius: 12px;
  background: transparent;
  color: var(--text-main);
  min-height: 54px;
  display: grid;
  justify-items: center;
  align-content: center;
  gap: 0.2rem;
  cursor: pointer;
  transition: all 0.2s ease;
}

.nav-item.active {
  background: var(--input-bg);
}

.icon {
  font-size: 1.1rem;
  line-height: 1;
}

.label {
  font: 700 0.8rem/1 'Outfit', sans-serif;
}
</style>
