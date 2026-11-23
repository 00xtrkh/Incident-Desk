import api, { sessionKey } from './api'

export const authService = {
  async login(form) { return (await api.post('/auth/login', form)).data },
  register(form) { return api.post('/auth/register', form) },
  async profile() { return (await api.get('/api/profile')).data },
  async updateProfile(form) { return (await api.put('/api/profile', form)).data },
  password(form) { return api.put('/api/profile/password', form) },
  save(session) { sessionStorage.setItem(sessionKey, JSON.stringify(session)) },
  clear() { sessionStorage.removeItem(sessionKey) },
}
