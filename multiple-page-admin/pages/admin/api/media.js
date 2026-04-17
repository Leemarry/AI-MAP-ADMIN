import sysRequest from '@/services/sysAxios'

export const mediaApi = {
  getVideoPage(params) {
    return sysRequest.get('/video/page', { params })
  },

  getVideoById(id) {
    return sysRequest.get(`/video/${id}`)
  },

  deleteVideo(id) {
    return sysRequest.delete(`/video/${id}`)
  },

  batchDeleteVideo(ids) {
    return sysRequest.post('/video/batch-delete', { ids })
  },

  downloadVideo(id) {
    return sysRequest.get(`/video/download/${id}`, { responseType: 'blob' })
  },

  batchDownloadVideo(ids) {
    return sysRequest.post('/video/batch-download', { ids }, { responseType: 'blob' })
  },

  getImagePage(params) {
    return sysRequest.get('/image/page', { params })
  },

  getImageById(id) {
    return sysRequest.get(`/image/${id}`)
  },

  deleteImage(id) {
    return sysRequest.delete(`/image/${id}`)
  },

  batchDeleteImage(ids) {
    return sysRequest.post('/image/batch-delete', { ids })
  },

  downloadImage(id) {
    return sysRequest.get(`/image/download/${id}`, { responseType: 'blob' })
  },

  batchDownloadImage(ids) {
    return sysRequest.post('/image/batch-download', { ids }, { responseType: 'blob' })
  }
}
