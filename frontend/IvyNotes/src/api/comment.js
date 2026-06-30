import request from './request'

export const commentApi = {
  list: (noteId) => request.get('/comments', { params: { noteId } }),
  create: (data) => request.post('/comments', data),
  delete: (id) => request.delete('/comments/' + id)
}
