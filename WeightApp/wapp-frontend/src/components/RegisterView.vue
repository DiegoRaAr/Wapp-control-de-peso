<script setup>
import { ref } from 'vue'
import { register } from '../services/authService'

const emit = defineEmits(['success'])

const form = ref({
  name: '',
  email: '',
  password: '',
  birthDate: '',
  height: 170,
  weight: 70
})

const loading = ref(false)
const error = ref('')
const success = ref('')

async function submitRegister() {
  loading.value = true
  error.value = ''
  success.value = ''

  try {
    const response = await register(form.value)
    success.value = 'Registro exitoso.'
    emit('success', response.token)
  } catch (err) {
    error.value = err.message
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <section class="panel">
    <header class="panel-header">
      <h2>Crear cuenta</h2>
      <p>Registrate para empezar a seguir tu progreso.</p>
    </header>

    <form class="form" @submit.prevent="submitRegister">
      <label>
        Nombre
        <input v-model="form.name" type="text" placeholder="Tu nombre" required />
      </label>

      <label>
        Correo
        <input v-model="form.email" type="email" placeholder="tu@email.com" required />
      </label>

      <label>
        Contrasena
        <input v-model="form.password" type="password" minlength="6" placeholder="Minimo 6 caracteres" required />
      </label>

      <div class="row">
        <label>
          Fecha de nacimiento
          <input v-model="form.birthDate" type="date" required />
        </label>

        <label>
          Altura (cm)
          <input v-model.number="form.height" type="number" min="1" required />
        </label>

        <label>
          Peso (kg)
          <input v-model.number="form.weight" type="number" min="1" required />
        </label>
      </div>

      <button :disabled="loading" type="submit">
        {{ loading ? 'Registrando...' : 'Crear cuenta' }}
      </button>

      <p v-if="error" class="message error">{{ error }}</p>
      <p v-if="success" class="message success">{{ success }}</p>
    </form>
  </section>
</template>

<style scoped>
.panel {
  background: var(--card-bg);
  color: var(--text-main);
  border: 1px solid var(--border-color);
  border-radius: 24px;
  padding: 1.5rem;
  backdrop-filter: blur(4px);
  box-shadow: 0 14px 40px -28px var(--shadow-color);
}

.panel-header h2 {
  margin: 0;
  font: 700 1.6rem/1.2 'Outfit', sans-serif;
}

.panel-header p {
  margin: 0.45rem 0 1.2rem;
  color: var(--text-soft);
}

.form {
  display: grid;
  gap: 0.85rem;
}

.row {
  display: grid;
  gap: 0.8rem;
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

label {
  display: grid;
  gap: 0.4rem;
  font-size: 0.95rem;
  color: var(--text-soft);
}

input {
  border: 1px solid var(--border-color);
  background: var(--input-bg);
  color: var(--text-main);
  border-radius: 12px;
  padding: 0.7rem 0.8rem;
  font: 500 0.95rem/1.2 'Manrope', sans-serif;
}

button {
  margin-top: 0.4rem;
  border: 0;
  border-radius: 12px;
  padding: 0.75rem 1rem;
  color: var(--btn-text);
  background: var(--btn-primary);
  font: 700 0.95rem/1 'Outfit', sans-serif;
  cursor: pointer;
  transition: transform 0.2s ease, background-color 0.2s ease;
}

button:hover:enabled {
  background: var(--btn-primary-hover);
  transform: translateY(-1px);
}

button:disabled {
  opacity: 0.75;
  cursor: default;
}

.message {
  margin: 0.1rem 0 0;
  font-size: 0.9rem;
}

.error {
  color: #d64545;
}

.success {
  color: #2f9e44;
}

@media (max-width: 800px) {
  .row {
    grid-template-columns: 1fr;
  }
}
</style>
