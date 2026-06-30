import request from './request'

export const noteApi = {
  list: (params) => request.get('/notes', { params }),
  detail: (id) => request.get(`/notes/${id}`),
  create: (data) => request.post('/notes', data),
  update: (id, data) => request.put(`/notes/${id}`, data),
  delete: (id) => request.delete(`/notes/${id}`),
  star: (id) => request.post(`/notes/${id}/star`),
  myList: (params) => request.get('/notes/my', { params })
}
