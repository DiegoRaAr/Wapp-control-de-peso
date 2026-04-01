<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import ConfigView from './components/ConfigView.vue'
import HomeView from './components/HomeView.vue'
import LoginView from './components/LoginView.vue'
import Navbar from './components/Navbar.vue'
import RegisterView from './components/RegisterView.vue'

const activeTab = ref('login')
const activeView = ref('home')
const token = ref('')
const systemDark = ref(false)

const matchMediaDark = window.matchMedia('(prefers-color-scheme: dark)')

const currentTheme = computed(() => (systemDark.value ? 'dark' : 'light'))

function updateSystemTheme(event) {
  systemDark.value = event.matches
}

function onAuthSuccess(receivedToken) {
  token.value = receivedToken
  activeView.value = 'home'
  activeTab.value = 'home'
}

function logout() {
  token.value = ''
  activeView.value = 'home'
  activeTab.value = 'login'
}

onMounted(() => {
  systemDark.value = matchMediaDark.matches
  matchMediaDark.addEventListener('change', updateSystemTheme)
})

onUnmounted(() => {
  matchMediaDark.removeEventListener('change', updateSystemTheme)
})
</script>

<template>
  <main :data-theme="currentTheme" class="auth-shell">
    <section class="auth-card">
      <Navbar v-if="token" v-model="activeView" />

      <header class="topbar">
        <div>
          <p class="eyebrow">wapp</p>
          <h1>Control saludable</h1>
        </div>
      </header>

      <template v-if="token">
        <HomeView v-if="activeView === 'home'" :token="token" @logout="logout" />
        <ConfigView v-else :token="token" />
      </template>
      <template v-else>
        <nav class="tabs">
          <button :class="{ active: activeTab === 'login' }" @click="activeTab = 'login'" type="button">
            Login
          </button>
          <button
            :class="{ active: activeTab === 'register' }"
            @click="activeTab = 'register'"
            type="button"
          >
            Registro
          </button>
        </nav>

        <Transition name="fade-slide" mode="out-in">
          <LoginView v-if="activeTab === 'login'" key="login" @success="onAuthSuccess" />
          <RegisterView v-else key="register" @success="onAuthSuccess" />
        </Transition>
      </template>
    </section>
  </main>
</template>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Manrope:wght@400;500;700&family=Outfit:wght@500;700;800&display=swap');

.auth-shell {
  --bg-main: #f4f4f5;
  --card-bg: #ffffff;
  --text-main: #1f1f23;
  --text-soft: #5f5f66;
  --border-color: #dddddf;
  --input-bg: #f8f8fa;
  --shadow-color: rgba(15, 15, 20, 0.14);
  --btn-primary: #2f2f36;
  --btn-primary-hover: #1f1f25;
  --btn-text: #ffffff;
  min-height: 100dvh;
  background: var(--bg-main);
  display: grid;
  place-items: center;
  position: relative;
  padding: clamp(0.5rem, 2vw, 1rem);
}

.auth-shell[data-theme='dark'] {
  --bg-main: #16161a;
  --card-bg: #1e1e23;
  --text-main: #f2f2f3;
  --text-soft: #b2b2b8;
  --border-color: #34343c;
  --input-bg: #26262d;
  --shadow-color: rgba(0, 0, 0, 0.45);
  --btn-primary: #d6d6db;
  --btn-primary-hover: #f2f2f5;
  --btn-text: #1c1c20;
}

.auth-card {
  width: min(780px, 100%);
  max-height: calc(100dvh - 1rem);
  border-radius: 28px;
  background: var(--card-bg);
  border: 1px solid var(--border-color);
  padding: clamp(0.9rem, 2vw, 1.2rem);
  box-shadow: 0 22px 45px -28px var(--shadow-color);
  overflow: auto;
}

.topbar {
  display: flex;
  justify-content: space-between;
  align-items: end;
  gap: 1rem;
  margin-bottom: 1rem;
}

.eyebrow {
  margin: 0;
  color: var(--text-soft);
  letter-spacing: 0.15em;
  text-transform: uppercase;
  font: 700 0.72rem/1 'Outfit', sans-serif;
}

h1 {
  margin: 0.25rem 0 0;
  color: var(--text-main);
  font: 800 clamp(1.5rem, 3vw, 2rem) / 1.05 'Outfit', sans-serif;
}

.tabs {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0.6rem;
  margin-bottom: 1rem;
}

.tabs button {
  border: 1px solid var(--border-color);
  border-radius: 12px;
  background: transparent;
  color: var(--text-main);
  padding: 0.65rem;
  font: 700 0.95rem/1 'Outfit', sans-serif;
  cursor: pointer;
  transition: all 0.2s ease;
}

.tabs button.active {
  background: var(--input-bg);
  transform: translateY(-1px);
}

.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: opacity 0.25s ease, transform 0.25s ease;
}

.fade-slide-enter-from,
.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(6px);
}

@media (max-width: 700px) {
  .auth-card {
    border-radius: 18px;
    max-height: calc(100dvh - 0.5rem);
  }

  .topbar {
    align-items: start;
    flex-direction: column;
  }
}
</style>
