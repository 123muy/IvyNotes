import request from './request'

export const authApi = {
  login: (params) => request.post('/auth/login', params),
  logout: () => request.post('/auth/logout')
}
