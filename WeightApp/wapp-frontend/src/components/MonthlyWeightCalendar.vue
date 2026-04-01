<script setup>
import { computed, ref, watch } from 'vue'
import { createWeight } from '../services/authService'

const props = defineProps({
  token: {
    type: String,
    required: true
  },
  userId: {
    type: Number,
    required: true
  },
  initialWeights: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['saved'])

const monthCursor = ref(new Date())
const localWeights = ref([])
const showModal = ref(false)
const selectedDate = ref('')
const selectedWeight = ref('')
const saving = ref(false)
const error = ref('')

watch(
  () => props.initialWeights,
  (newWeights) => {
    localWeights.value = [...newWeights]
  },
  { immediate: true }
)

function toIsoDate(date) {
  const d = new Date(date)
  const timezoneOffsetMs = d.getTimezoneOffset() * 60000
  return new Date(d.getTime() - timezoneOffsetMs).toISOString().slice(0, 10)
}

const monthLabel = computed(() =>
  new Intl.DateTimeFormat('es-ES', { month: 'long', year: 'numeric' }).format(monthCursor.value)
)

const weightByDate = computed(() => {
  const map = new Map()
  for (const entry of localWeights.value) {
    map.set(String(entry.date), Number(entry.weight))
  }
  return map
})

const calendarDays = computed(() => {
  const year = monthCursor.value.getFullYear()
  const month = monthCursor.value.getMonth()

  const first = new Date(year, month, 1)
  const last = new Date(year, month + 1, 0)

  const leading = (first.getDay() + 6) % 7
  const total = leading + last.getDate()
  const trailing = total % 7 === 0 ? 0 : 7 - (total % 7)

  const days = []

  for (let i = 0; i < leading; i += 1) {
    const day = new Date(year, month, -leading + i + 1)
    days.push({
      iso: toIsoDate(day),
      day: day.getDate(),
      currentMonth: false
    })
  }

  for (let d = 1; d <= last.getDate(); d += 1) {
    const day = new Date(year, month, d)
    days.push({
      iso: toIsoDate(day),
      day: d,
      currentMonth: true
    })
  }

  for (let i = 1; i <= trailing; i += 1) {
    const day = new Date(year, month + 1, i)
    days.push({
      iso: toIsoDate(day),
      day: i,
      currentMonth: false
    })
  }

  return days
})

function previousMonth() {
  monthCursor.value = new Date(monthCursor.value.getFullYear(), monthCursor.value.getMonth() - 1, 1)
}

function nextMonth() {
  monthCursor.value = new Date(monthCursor.value.getFullYear(), monthCursor.value.getMonth() + 1, 1)
}

function openDay(day) {
  selectedDate.value = day.iso
  const existing = weightByDate.value.get(day.iso)
  selectedWeight.value = existing === undefined ? '' : String(existing)
  error.value = ''
  showModal.value = true
}

async function saveWeightForDay() {
  const parsedWeight = Number(selectedWeight.value)
  if (!Number.isFinite(parsedWeight) || parsedWeight <= 0) {
    error.value = 'Ingresa un peso valido mayor a 0.'
    return
  }

  saving.value = true
  error.value = ''

  try {
    await createWeight(
      {
        userId: props.userId,
        weight: parsedWeight,
        date: selectedDate.value
      },
      props.token
    )

    const idx = localWeights.value.findIndex((entry) => String(entry.date) === selectedDate.value)
    if (idx >= 0) {
      localWeights.value[idx] = { ...localWeights.value[idx], weight: parsedWeight }
    } else {
      localWeights.value.push({ date: selectedDate.value, weight: parsedWeight })
    }

    emit('saved', { date: selectedDate.value, weight: parsedWeight })
    showModal.value = false
  } catch (err) {
    error.value = err.message
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <div class="calendar">
    <header class="calendar-header">
      <button type="button" @click="previousMonth">&lt;</button>
      <h4>{{ monthLabel }}</h4>
      <button type="button" @click="nextMonth">&gt;</button>
    </header>

    <div class="weekdays">
      <span>Lun</span>
      <span>Mar</span>
      <span>Mie</span>
      <span>Jue</span>
      <span>Vie</span>
      <span>Sab</span>
      <span>Dom</span>
    </div>

    <div class="grid">
      <button
        v-for="day in calendarDays"
        :key="day.iso"
        type="button"
        :class="['day', { outside: !day.currentMonth }]"
        @click="openDay(day)"
      >
        <span class="day-number">{{ day.day }}</span>
        <span v-if="weightByDate.has(day.iso)" class="day-weight">{{ weightByDate.get(day.iso) }} kg</span>
        <span v-else class="day-empty">-</span>
      </button>
    </div>

    <div v-if="showModal" class="modal-backdrop" @click.self="showModal = false">
      <article class="modal">
        <h4>Peso del dia {{ selectedDate }}</h4>
        <label>
          Peso (kg)
          <input v-model="selectedWeight" type="number" min="1" step="0.1" />
        </label>
        <p v-if="error" class="error">{{ error }}</p>
        <div class="actions">
          <button type="button" @click="showModal = false">Cancelar</button>
          <button type="button" :disabled="saving" @click="saveWeightForDay">
            {{ saving ? 'Guardando...' : 'Guardar' }}
          </button>
        </div>
      </article>
    </div>
  </div>
</template>

<style scoped>
.calendar {
  display: grid;
  gap: 0.8rem;
}

.calendar-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.6rem;
}

.calendar-header h4 {
  margin: 0;
  text-transform: capitalize;
  font: 700 1rem/1.2 'Outfit', sans-serif;
}

.weekdays {
  display: grid;
  grid-template-columns: repeat(7, minmax(0, 1fr));
  gap: 0.4rem;
}

.weekdays span {
  text-align: center;
  color: var(--text-soft);
  font: 600 0.75rem/1 'Manrope', sans-serif;
}

.grid {
  display: grid;
  grid-template-columns: repeat(7, minmax(0, 1fr));
  gap: 0.4rem;
}

.day {
  min-height: 74px;
  border: 1px solid var(--border-color);
  border-radius: 10px;
  background: var(--input-bg);
  padding: 0.4rem;
  display: grid;
  align-content: space-between;
  justify-items: start;
}

.day.outside {
  opacity: 0.5;
}

.day-number {
  font: 700 0.85rem/1 'Outfit', sans-serif;
}

.day-weight {
  font: 600 0.72rem/1.2 'Manrope', sans-serif;
  color: var(--text-main);
}

.day-empty {
  font: 600 0.72rem/1.2 'Manrope', sans-serif;
  color: var(--text-soft);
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
  border-radius: 14px;
  padding: 1rem;
  display: grid;
  gap: 0.8rem;
}

.modal h4 {
  margin: 0;
}

label {
  display: grid;
  gap: 0.35rem;
  color: var(--text-soft);
}

input {
  border: 1px solid var(--border-color);
  border-radius: 10px;
  background: var(--input-bg);
  color: var(--text-main);
  padding: 0.7rem 0.8rem;
}

.actions {
  display: flex;
  justify-content: end;
  gap: 0.6rem;
}

.error {
  margin: 0;
  color: #d64545;
}
</style>
