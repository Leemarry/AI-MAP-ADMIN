import request from '@/services/userAxios'

export const userApi = {
  getPage(params) {
    return request.get('/user/page', { params })
  },

  getById(id) {
    return request.get(`/user/${id}`)
  },

  create(data) {
    return request.post('/user', data)
  },

  update(id, data) {
    return request.put(`/user/${id}`, data)
  },

  delete(id) {
    return request.delete(`/user/${id}`)
  },

  assignRoles(userId, roleIds) {
    return request.post(`/user/${userId}/roles`, roleIds)
  }
}
