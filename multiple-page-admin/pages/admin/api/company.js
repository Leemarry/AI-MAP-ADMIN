import request from '@/services/userAxios'

export const companyApi = {
  getPage(params) {
    return request.get('/company/page', { params })
  },

  getById(id) {
    return request.get(`/company/${id}`)
  },

  create(data) {
    return request.post('/company', data)
  },

  update(id, data) {
    return request.put(`/company/${id}`, data)
  },

  listAll() {
    return request.get('/company/list')
  },

  delete(id) {
    return request.delete(`/company/${id}`)
  }
}
