import http, { upload } from './http'

export const account = {
  login: form => http.post('/auth/login', form, { guest: true }),
  register: form => http.post('/auth/register', form, { guest: true }),
  logout: () => http.post('/auth/logout'),
  current: () => http.get('/auth/me'),
  changeName: name => http.put('/auth/me', { name }),
  changeAvatar: file => upload('/auth/avatar', [file]),
  users: params => http.get('/users', { params }),
  setEnabled: (id, enabled) => http.put('/users/' + id + '/status', { enabled })
}
