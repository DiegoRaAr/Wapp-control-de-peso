<script setup>
import { computed, onMounted, ref } from 'vue'
import NumberSpinner from './NumberSpinner.vue'
import MonthlyWeightCalendar from './MonthlyWeightCalendar.vue'
import WeightLineChart from './WeightLineChart.vue'
import { createWeight, getCurrentUser, getWeightsByUser } from '../services/authService'

const props = defineProps({
  token: {
    type: String,
    required: true
  }
})

const emit = defineEmits(['logout'])

const user = ref(null)
const showModal = ref(false)
const loading = ref(false)
const error = ref('')
const message = ref('')
const todayWeight = ref(70)
const hasTodayWeight = ref(false)
const weights = ref([])
const chartRange = ref('7d')
const variationRange = ref('7d')

function getTodayDateString() {
  const today = new Date()
  const timezoneOffsetMs = today.getTimezoneOffset() * 60000
  return new Date(today.getTime() - timezoneOffsetMs).toISOString().slice(0, 10)
}

const currentWeightLabel = computed(() => {
  if (!user.value) return 'Cargando...'
  const weight = Number(user.value.weight)
  const formatted = Number.isInteger(weight) ? weight.toString() : weight.toFixed(1)
  return `${formatted}kg`
})

const bmiValue = computed(() => {
  if (!user.value || !user.value.height || !user.value.weight) return null
  const heightMeters = Number(user.value.height) / 100
  if (heightMeters <= 0) return null
  const bmi = Number(user.value.weight) / (heightMeters * heightMeters)
  return Number(bmi.toFixed(1))
})

const bmiStatus = computed(() => {
  if (bmiValue.value === null) return 'Sin datos'
  if (bmiValue.value < 18.5) return 'Bajo peso'
  if (bmiValue.value < 25) return 'Normal'
  if (bmiValue.value < 30) return 'Sobrepeso'
  return 'Obesidad'
})

const last7DaysWeights = computed(() => {
  const today = new Date(getTodayDateString())
  const start = new Date(today)
  start.setDate(today.getDate() - 6)

  return [...weights.value]
    .filter((entry) => {
      const entryDate = new Date(entry.date)
      return entryDate >= start && entryDate <= today
    })
    .sort((a, b) => String(a.date).localeCompare(String(b.date)))
})

const chartWeights = computed(() => {
  const today = new Date(getTodayDateString())

  const sortedWeights = [...weights.value].sort((a, b) => String(a.date).localeCompare(String(b.date)))

  if (chartRange.value === 'all') {
    return sortedWeights
  }

  const start = new Date(today)
  if (chartRange.value === '30d') {
    start.setDate(today.getDate() - 29)
  } else {
    start.setDate(today.getDate() - 6)
  }

  return sortedWeights.filter((entry) => {
    const entryDate = new Date(entry.date)
    return entryDate >= start && entryDate <= today
  })
})

const chartTitle = computed(() => {
  if (chartRange.value === '30d') return 'Evolucion de peso (ultimo mes)'
  if (chartRange.value === 'all') return 'Evolucion de peso (historico)'
  return 'Evolucion de peso (ultimos 7 dias)'
})

const variationWeights = computed(() => {
  const today = new Date(getTodayDateString())

  const sortedWeights = [...weights.value].sort((a, b) => String(a.date).localeCompare(String(b.date)))

  if (variationRange.value === 'all') {
    return sortedWeights
  }

  const start = new Date(today)
  if (variationRange.value === '30d') {
    start.setDate(today.getDate() - 29)
  } else {
    start.setDate(today.getDate() - 6)
  }

  return sortedWeights.filter((entry) => {
    const entryDate = new Date(entry.date)
    return entryDate >= start && entryDate <= today
  })
})

const variationTitle = computed(() => {
  if (variationRange.value === '30d') return 'Variacion (ultimo mes)'
  if (variationRange.value === 'all') return 'Variacion (historico)'
  return 'Variacion (ultimos 7 dias)'
})

const weeklyVariation = computed(() => {
  if (variationWeights.value.length < 2) return null

  const first = Number(variationWeights.value[0].weight)
  const last = Number(variationWeights.value[variationWeights.value.length - 1].weight)
  const variation = first - last
  return Number(variation.toFixed(1))
})

const weeklyVariationMessage = computed(() => {
  if (weeklyVariation.value === null) {
    if (variationRange.value === '30d') {
      return 'Necesitas al menos 2 registros en el ultimo mes para calcular la variacion.'
    }
    if (variationRange.value === 'all') {
      return 'Necesitas al menos 2 registros en tu historico para calcular la variacion.'
    }
    return 'Necesitas al menos 2 registros en los ultimos 7 dias para calcular la variacion.'
  }
  if (weeklyVariation.value > 0) {
    if (variationRange.value === '30d') return 'Bajaste de peso en el ultimo mes, sigue asi.'
    if (variationRange.value === 'all') return 'Tu tendencia historica muestra descenso de peso, excelente.'
    return 'Bajaste de peso esta semana, sigue asi.'
  }
  if (weeklyVariation.value < 0) {
    if (variationRange.value === '30d') return 'Subiste de peso en el ultimo mes, tu puedes.'
    if (variationRange.value === 'all') return 'Tu tendencia historica muestra aumento de peso, animo.'
    return 'Subiste de peso esta semana, tu puedes.'
  }
  if (variationRange.value === '30d') return 'Tu peso se mantuvo estable en el ultimo mes.'
  if (variationRange.value === 'all') return 'Tu tendencia historica se mantiene estable.'
  return 'Tu peso se mantuvo estable esta semana.'
})

async function loadUser() {
  try {
    user.value = await getCurrentUser(props.token)
    todayWeight.value = user.value.weight

    weights.value = await getWeightsByUser(user.value.id, props.token)
    hasTodayWeight.value = weights.value.some((weightEntry) => weightEntry.date === getTodayDateString())
  } catch (err) {
    error.value = err.message
  }
}

async function saveWeight() {
  if (!user.value) return

  loading.value = true
  error.value = ''
  message.value = ''

  try {
    await createWeight(
      {
        userId: user.value.id,
        weight: Number(todayWeight.value),
        date: getTodayDateString()
      },
      props.token
    )

    user.value.weight = Number(todayWeight.value)
    weights.value = await getWeightsByUser(user.value.id, props.token)
    hasTodayWeight.value = true
    showModal.value = false
    message.value = 'Peso actualizado correctamente.'
  } catch (err) {
    error.value = err.message
  } finally {
    loading.value = false
  }
}

async function onCalendarSaved() {
  weights.value = await getWeightsByUser(user.value.id, props.token)
  hasTodayWeight.value = weights.value.some((weightEntry) => weightEntry.date === getTodayDateString())
  const todayEntry = weights.value.find((weightEntry) => weightEntry.date === getTodayDateString())
  if (todayEntry) {
    user.value.weight = Number(todayEntry.weight)
  }
}

onMounted(loadUser)
</script>

<template>
  <section class="panel">
    <header class="home-header">
      <div>
        <h2>Tu peso de hoy: {{ currentWeightLabel }}</h2>
      </div>
      <button class="fab" aria-label="add" type="button" @click="showModal = true">+</button>
    </header>

    <p v-if="error" class="error">{{ error }}</p>
    <p v-if="!error" :class="hasTodayWeight ? 'success' : 'warning'">
      {{
        hasTodayWeight
          ? 'Tu peso esta actualizado al dia de hoy.'
          : 'Aun no has ingresado tu peso de hoy. Registralo ahora.'
      }}
    </p>
    <p v-if="message" class="success">{{ message }}</p>

    <div v-if="showModal" class="modal-backdrop" @click.self="showModal = false">
      <article class="modal">
        <h2>Registrar peso</h2>
        <NumberSpinner v-model="todayWeight" label="Tu peso de hoy" :min="20" :max="350" :step="0.1" />

        <div class="actions">
          <button type="button" @click="showModal = false">Cancelar</button>
          <button type="button" :disabled="loading" @click="saveWeight">
            {{ loading ? 'Guardando...' : 'Guardar' }}
          </button>
        </div>
      </article>
    </div>
  </section>

  <section class="panel" style="margin-top: 1.5rem">
    <div class="imc-row">
      <h2>Indice de Masa Corporal (IMC):</h2>
      <h2>{{ bmiValue ?? '-' }} - {{ bmiStatus }}</h2>
      
    </div>
    <div>
    <h5>Calculado con tu peso actual ({{ user?.weight ?? '-' }} kg) y tu altura ({{ user?.height ?? '-' }} cm).</h5>
    </div>
  </section>

  <section class="panel" style="margin-top: 1.5rem">
    <div class="chart-header">
      <h3>{{ chartTitle }}</h3>
      <div class="range-group" role="group" aria-label="Filtro de rango de peso">
        <button
          type="button"
          :class="['range-btn', chartRange === '7d' ? 'active' : '']"
          @click="chartRange = '7d'"
        >
          7 dias
        </button>
        <button
          type="button"
          :class="['range-btn', chartRange === '30d' ? 'active' : '']"
          @click="chartRange = '30d'"
        >
          1 mes
        </button>
        <button
          type="button"
          :class="['range-btn', chartRange === 'all' ? 'active' : '']"
          @click="chartRange = 'all'"
        >
          Historico
        </button>
      </div>
    </div>
    <WeightLineChart :weights="chartWeights" />
  </section>

  <section class="panel" style="margin-top: 1.5rem">
    <div class="chart-header">
      <h3>{{ variationTitle }}</h3>
      <div class="range-group" role="group" aria-label="Filtro de rango de variacion">
        <button
          type="button"
          :class="['range-btn', variationRange === '7d' ? 'active' : '']"
          @click="variationRange = '7d'"
        >
          7 dias
        </button>
        <button
          type="button"
          :class="['range-btn', variationRange === '30d' ? 'active' : '']"
          @click="variationRange = '30d'"
        >
          1 mes
        </button>
        <button
          type="button"
          :class="['range-btn', variationRange === 'all' ? 'active' : '']"
          @click="variationRange = 'all'"
        >
          Historico
        </button>
      </div>
    </div>
    <p class="variation-value">
      {{ weeklyVariation === null ? '-' : `${weeklyVariation} kg` }}
    </p>
    <p :class="['variation-message', weeklyVariation !== null && weeklyVariation < 0 ? 'warning' : 'success']">
      {{ weeklyVariationMessage }}
    </p>
  </section>

  

  
</template>

<style scoped>
.panel {
  background: var(--card-bg);
  color: var(--text-main);
  border: 1px solid var(--border-color);
  border-radius: 24px;
  padding: 1.5rem;
  box-shadow: 0 14px 40px -28px var(--shadow-color);
}

.home-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 1rem;
  margin-bottom: 1rem;
}

h2 {
  margin: 0;
  font: 700 1.6rem/1.2 'Outfit', sans-serif;
}

h3 {
  margin: 0 0 0.35rem;
  font: 700 1.2rem/1.2 'Outfit', sans-serif;
}

.chart-caption {
  margin: 0 0 0.8rem;
  color: var(--text-soft);
}

.chart-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.8rem;
  margin-bottom: 0.6rem;
}

.range-group {
  display: inline-flex;
  border: 1px solid var(--border-color);
  border-radius: 12px;
  overflow: hidden;
}

.range-btn {
  border: 0;
  border-right: 1px solid var(--border-color);
  border-radius: 0;
  background: var(--input-bg);
  color: var(--text-main);
  padding: 0.5rem 0.75rem;
  font: 700 0.82rem/1 'Outfit', sans-serif;
}

.range-btn:last-child {
  border-right: 0;
}

.range-btn.active {
  background: var(--btn-primary);
  color: var(--btn-text);
}

.imc-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 0.6rem;
}

.imc-grid p {
  margin: 0;
}

.imc-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 0.8rem;
}

.variation-value {
  margin: 0;
  font: 700 1.6rem/1.2 'Outfit', sans-serif;
}

.variation-message {
  margin: 0.35rem 0 0;
  font: 500 0.95rem/1.3 'Manrope', sans-serif;
}

button {
  border: 0;
  border-radius: 12px;
  padding: 0.7rem 1rem;
  color: var(--btn-text);
  background: var(--btn-primary);
  font: 700 0.9rem/1 'Outfit', sans-serif;
  cursor: pointer;
  transition: background-color 0.2s ease;
}

button:hover {
  background: var(--btn-primary-hover);
}

.fab {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  font-size: 1.6rem;
  line-height: 1;
  display: grid;
  place-items: center;
  padding: 0;
}

.error,
.success {
  margin: 0;
  font: 500 0.9rem/1.3 'Manrope', sans-serif;
}

.warning {
  margin: 0;
  color: #c27a00;
  font: 500 0.9rem/1.3 'Manrope', sans-serif;
}

.error {
  color: #d64545;
}

.success {
  color: #2f9e44;
}

.modal-backdrop {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.45);
  display: grid;
  place-items: center;
  padding: 1rem;
}

.modal {
  width: min(360px, 100%);
  background: var(--card-bg);
  border: 1px solid var(--border-color);
  border-radius: 16px;
  padding: 1rem;
  display: grid;
  gap: 0.9rem;
}

.modal h3 {
  margin: 0;
}

.actions {
  display: flex;
  justify-content: end;
  gap: 0.6rem;
}

@media (max-width: 700px) {
  .home-header {
    flex-direction: column;
  }

  .chart-header {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
