import request from './request'

export const userApi = {
  getMe: () => request.get('/users/me'),
  updateMe: (data) => request.put('/users/me', data),
  updatePassword: (data) => request.put('/users/me/password', data),
  getUserProfile: (id) => request.get(`/users/${id}`),
  list: (params) => request.get('/users', { params })
}
