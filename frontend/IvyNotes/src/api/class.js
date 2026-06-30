import request from './request'

export const classApi = {
  listMy: () => request.get('/classes/my'),
  listTeacher: () => request.get('/classes/teacher'),
  detail: (id) => request.get('/classes/' + id),
  students: (id) => request.get('/classes/' + id + '/students'),
  create: (data) => request.post('/classes', data),
  join: (inviteCode) => request.post('/classes/join', null, { params: { inviteCode } })
}
