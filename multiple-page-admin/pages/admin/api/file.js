import request from '@/services/fileAxios'

export const fileApi = {
  getPreview(fileId) {
    return request.get(`/minio/preview/${fileId}`)
  },

  upload(file, businessType = 'avatar') {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('businessType', businessType)
    return request.post('/minio/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  }
}
