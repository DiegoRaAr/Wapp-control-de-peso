<script setup>
import { ref } from 'vue'
import { login } from '../services/authService'

const emit = defineEmits(['success'])

const form = ref({
  email: '',
  password: ''
})

const loading = ref(false)
const error = ref('')
const success = ref('')

async function submitLogin() {
  loading.value = true
  error.value = ''
  success.value = ''

  try {
    const response = await login(form.value)
    success.value = 'Inicio de sesion exitoso.'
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
      <h2>Bienvenido</h2>
      <p>Inicia sesion para continuar en wApp.</p>
    </header>

    <form class="form" @submit.prevent="submitLogin">
      <label>
        Correo
        <input v-model="form.email" type="email" placeholder="tu@email.com" required />
      </label>

      <label>
        Contrasena
        <input v-model="form.password" type="password" placeholder="******" required />
      </label>

      <button :disabled="loading" type="submit">
        {{ loading ? 'Ingresando...' : 'Iniciar sesion' }}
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
</style>
