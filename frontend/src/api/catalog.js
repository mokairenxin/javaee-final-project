import http, { upload } from './http'

export const catalog = {
  categories: () => http.get('/categories'),
  saveCategory: (id, data) => id ? http.put('/categories/' + id, data) : http.post('/categories', data),
  deleteCategory: id => http.delete('/categories/' + id),
  list: params => http.get('/equipment', { params }),
  detail: id => http.get('/equipment/' + id),
  save: (id, data) => id ? http.put('/equipment/' + id, data) : http.post('/equipment', data),
  delete: id => http.delete('/equipment/' + id),
  cover: (id, file) => upload('/equipment/' + id + '/cover', [file])
}
