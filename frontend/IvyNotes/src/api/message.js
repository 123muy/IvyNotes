import request from './request'

export const messageApi = {
  unreadCount: () => request.get('/messages/unread-count'),
  list: (page = 1, size = 20) => request.get('/messages', { params: { page, size } }),
  markRead: (id) => request.put('/messages/' + id + '/read')
}
