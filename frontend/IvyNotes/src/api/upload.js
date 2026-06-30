import request from './request'

export const uploadApi = {
  image: (file) => {
    const formData = new FormData()
    formData.append('file', file)
    return request.post('/upload/image', formData)
  }
}
