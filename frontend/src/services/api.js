import axios from 'axios'

export const sessionKey = 'incident-desk.session'
export function readSession() {
  try { return JSON.parse(sessionStorage.getItem(sessionKey)) } catch { return null }
}

const api = axios.create({ baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080', timeout: 12000 })

api.interceptors.request.use(config => {
  if (config.url.startsWith('/api/')) {
    const session = readSession()
    if (session?.token) config.headers.Authorization = 'Bearer ' + session.token
  }
  return config
})

api.interceptors.response.use(response => response, error => {
  const config = error.config
  if (error.response?.status === 401 && config?.url.startsWith('/api/') &&
      config.headers.Authorization === 'Bearer ' + readSession()?.token) {
    sessionStorage.removeItem(sessionKey)
    window.location.replace('/login?expired=1')
  }
  return Promise.reject(error)
})

export function explain(error) {
  const data = error.response?.data
  if (data?.fields) {
    const labels = { fullName: 'Nom', email: 'E-mail', title: 'Titre', description: 'Description', priority: 'Priorité', password: 'Mot de passe' }
    return data.message + ' · ' + Object.keys(data.fields).map(key => labels[key] || key).join(', ')
  }
  return data?.message || 'Le serveur est injoignable. Vérifiez la connexion à l’API.'
}
export default api
