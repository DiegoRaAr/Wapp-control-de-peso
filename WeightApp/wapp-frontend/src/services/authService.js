const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8081'

async function request(path, payload, token, method = 'POST') {
  const headers = { 'Content-Type': 'application/json' }
  if (token) {
    headers.Authorization = `Bearer ${token}`
  }

  const response = await fetch(`${API_BASE_URL}${path}`, {
    method,
    headers,
    body: payload ? JSON.stringify(payload) : undefined
  })

  const data = await response.json().catch(() => ({}))

  if (!response.ok) {
    throw new Error(data.error || 'Ocurrio un error en la solicitud')
  }

  return data
}

export function login(payload) {
  return request('/auth/login', payload)
}

export function register(payload) {
  return request('/auth/register', payload)
}

export function getCurrentUser(token) {
  return request('/users/me', null, token, 'GET')
}

export function createWeight(payload, token) {
  return request('/weights', payload, token, 'POST')
}

export function getWeightsByUser(userId, token) {
  return request(`/weights?userId=${userId}`, null, token, 'GET')
}

export function updateCurrentUser(payload, token) {
  return request('/users/me', payload, token, 'PUT')
}
