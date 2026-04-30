import request from '@/services/userAxios'

export const roleApi = {
  getPage(params) {
    return request.get('/role/page', { params })
  },

  getList(params) {
    return request.get('/role/list', { params })
  },

  getById(id) {
    return request.get(`/role/${id}`)
  },

  create(data) {
    return request.post('/role', data)
  },

  update(id, data) {
    return request.put(`/role/${id}`, data)
  },

  delete(id) {
    return request.delete(`/role/${id}`)
  },

  assignMenus(data) {
    return request.post('/role-menu/assign', data)
  },

  getRoleMenuIds(roleId) {
    return request.get(`/role-menu/role/${roleId}`)
  }
}
