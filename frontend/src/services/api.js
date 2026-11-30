import axios from 'axios'

const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  withCredentials: true,
})

api.interceptors.request.use((config) => {
  if (['post', 'put', 'patch', 'delete'].includes(config.method)) {
    config.headers.set('X-Mini-Booking', '1')
  }
  return config
})

export function getApiErrorMessage(error, fallback) {
  if (!error.response) return 'No se pudo conectar con el servidor.'

  const data = error.response.data
  if (data?.errors) return Object.values(data.errors).join(' ')
  return data?.message || fallback
}

export default api
