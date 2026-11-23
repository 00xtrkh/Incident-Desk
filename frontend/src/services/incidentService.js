import api from './api'

export const incidentService = {
  async list(role) {
    const path = { EMPLOYEE: '/my', TECHNICIAN: '/assigned', ADMIN: '' }[role]
    return (await api.get('/api/incidents' + path)).data
  },
  async detail(id) { return (await api.get('/api/incidents/' + id)).data },
  async create(form) { return (await api.post('/api/incidents', form)).data },
  assign(id, technician) { return api.put(`/api/incidents/${id}/assign/${technician}`) },
  status(id, status) { return api.put(`/api/incidents/${id}/status`, { status }) },
  comment(id, body) { return api.post(`/api/incidents/${id}/comments`, { body }) },
  async users() { return (await api.get('/api/admin/users')).data },
  async stats() { return (await api.get('/api/admin/statistics')).data },
  enable(id, enabled) { return api.put(`/api/admin/users/${id}/${enabled ? 'enable' : 'disable'}`) },
}
