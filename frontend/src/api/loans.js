import http, { download, upload } from './http'

export const loans = {
  list: params => http.get('/loans', { params }),
  save: (id, data) => id ? http.put('/loans/' + id, data) : http.post('/loans', data),
  delete: id => http.delete('/loans/' + id),
  act: (id, action, remark) => http.put('/loans/' + id + '/' + action, { remark }),
  upload: (id, files) => upload('/loans/' + id + '/attachments', files, true),
  download: file => download('/attachments/' + file.id, file.name),
  export: params => download('/loans/export', '借还记录.xlsx', params)
}
