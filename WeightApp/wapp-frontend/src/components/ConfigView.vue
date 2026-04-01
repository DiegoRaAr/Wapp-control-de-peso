<script setup>
import { onMounted, ref } from 'vue'
import { createWeight, getCurrentUser, getWeightsByUser, updateCurrentUser } from '../services/authService'
import MonthlyWeightCalendar from './MonthlyWeightCalendar.vue'

const props = defineProps({
  token: {
    type: String,
    required: true
  }
})

const loading = ref(false)
const saving = ref(false)
const error = ref('')
const success = ref('')
const showModal = ref(false)
const weights = ref([])

const profile = ref({
  id: null,
  name: '',
  email: '',
  birthDate: '',
  height: 170,
  weight: 70
})

const form = ref({
  name: '',
  birthDate: '',
  height: 170,
  weight: 70
})

function getTodayDateString() {
  const today = new Date()
  const timezoneOffsetMs = today.getTimezoneOffset() * 60000
  return new Date(today.getTime() - timezoneOffsetMs).toISOString().slice(0, 10)
}

function openEditModal() {
  form.value = {
    name: profile.value.name,
    birthDate: profile.value.birthDate,
    height: profile.value.height,
    weight: profile.value.weight
  }
  showModal.value = true
}

async function loadProfile() {
  loading.value = true
  error.value = ''

  try {
    const user = await getCurrentUser(props.token)
    profile.value = {
      id: user.id,
      name: user.name,
      email: user.email,
      birthDate: user.birthDate,
      height: user.height,
      weight: user.weight
    }

    weights.value = await getWeightsByUser(user.id, props.token)
  } catch (err) {
    error.value = err.message
  } finally {
    loading.value = false
  }
}

async function onCalendarSaved() {
  if (!profile.value.id) return

  weights.value = await getWeightsByUser(profile.value.id, props.token)
  const todayEntry = weights.value.find((weightEntry) => weightEntry.date === getTodayDateString())
  if (todayEntry) {
    profile.value.weight = Number(todayEntry.weight)
  }
}

async function saveProfile() {
  saving.value = true
  error.value = ''
  success.value = ''

  try {
    await updateCurrentUser(
      {
        name: form.value.name,
        email: profile.value.email,
        birthDate: form.value.birthDate,
        height: Number(form.value.height),
        weight: Number(form.value.weight)
      },
      props.token
    )

    await createWeight(
      {
        userId: profile.value.id,
        weight: Number(form.value.weight),
        date: getTodayDateString()
      },
      props.token
    )

    profile.value = {
      ...profile.value,
      name: form.value.name,
      birthDate: form.value.birthDate,
      height: Number(form.value.height),
      weight: Number(form.value.weight)
    }

    showModal.value = false
    success.value = 'Datos personales actualizados correctamente.'
  } catch (err) {
    error.value = err.message
  } finally {
    saving.value = false
  }
}

onMounted(loadProfile)
</script>

<template>
  <section class="panel">
    <h2>Configuración de datos personales</h2>

    <p v-if="loading">Cargando datos...</p>
    <p v-if="error" class="error">{{ error }}</p>
    <p v-if="success" class="success">{{ success }}</p>

    <div v-if="!loading" class="info-grid">
      <p><strong>Nombre:</strong> {{ profile.name }}</p>
      <p><strong>Correo:</strong> {{ profile.email }}</p>
      <p><strong>Fecha de nacimiento:</strong> {{ profile.birthDate }}</p>
      <p><strong>Altura:</strong> {{ profile.height }} cm</p>
      <p><strong>Peso:</strong> {{ profile.weight }} kg</p>
    </div>

    <button v-if="!loading" type="button" @click="openEditModal">Edita informacion personal</button>

    <div v-if="showModal" class="modal-backdrop" @click.self="showModal = false">
      <article class="modal">
        <h3>Editar informacion personal</h3>
        <form class="form" @submit.prevent="saveProfile">
          <label>
            Nombre
            <input v-model="form.name" type="text" required />
          </label>

          <label>
            Fecha de nacimiento
            <input v-model="form.birthDate" type="date" required />
          </label>

          <div class="row">
            <label>
              Altura (cm)
              <input v-model.number="form.height" type="number" min="1" required />
            </label>

            <label>
              Peso (kg)
              <input v-model.number="form.weight" type="number" min="1" step="0.1" required />
            </label>
          </div>

          <div class="actions">
            <button type="button" @click="showModal = false">Cancelar</button>
            <button type="submit" :disabled="saving">
              {{ saving ? 'Guardando...' : 'Guardar' }}
            </button>
          </div>
        </form>
      </article>
    </div>
  </section>

  <section class="panel" style="margin-top: 1.5rem">
    <h2>Configuración de peso</h2>
    <MonthlyWeightCalendar
      v-if="profile.id"
      :token="token"
      :user-id="profile.id"
      :initial-weights="weights"
      @saved="onCalendarSaved"
    />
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

h2 {
  margin: 0 0 0.5rem;
  font: 700 1.5rem/1.2 'Outfit', sans-serif;
}

.subtitle {
  margin: 0 0 0.9rem;
  color: var(--text-soft);
}

.info-grid {
  display: grid;
  gap: 0.4rem;
  margin-bottom: 1rem;
}

.info-grid p {
  margin: 0;
}

.form {
  display: grid;
  gap: 0.85rem;
  min-width: 0;
}

label {
  display: grid;
  gap: 0.35rem;
  font: 600 0.9rem/1.2 'Manrope', sans-serif;
  color: var(--text-soft);
  min-width: 0;
}

input {
  border: 1px solid var(--border-color);
  border-radius: 10px;
  background: var(--input-bg);
  color: var(--text-main);
  padding: 0.7rem 0.8rem;
  font: 500 0.92rem/1 'Manrope', sans-serif;
  width: 100%;
  max-width: 100%;
}

.row {
  display: grid;
  grid-template-columns: 1fr;
  gap: 0.8rem;
  min-width: 0;
}

button {
  border: 0;
  border-radius: 12px;
  padding: 0.7rem 1rem;
  color: var(--btn-text);
  background: var(--btn-primary);
  font: 700 0.9rem/1 'Outfit', sans-serif;
  cursor: pointer;
}

button:disabled {
  opacity: 0.7;
  cursor: default;
}

.error,
.success {
  margin: 0.35rem 0 0;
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
  width: min(460px, 100%);
  background: var(--card-bg);
  border: 1px solid var(--border-color);
  border-radius: 16px;
  padding: 1rem;
  display: grid;
  gap: 0.8rem;
  box-sizing: border-box;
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
  .modal {
    width: 100%;
  }
}
</style>
