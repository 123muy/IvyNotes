import request from './request'

export const statsApi = {
  dashboard: () => request.get('/stats/dashboard')
}
