import request from '@/services/userAxios'

export const menuApi = {
  getTree() {
    return request.get('/menu/tree')
  },

  getTreeForAssign() {
    return request.get('/menu/tree-for-assign')
  },

  getById(id) {
    return request.get(`/menu/${id}`)
  },

  create(data) {
    return request.post('/menu', data)
  },

  update(id, data) {
    return request.put(`/menu/${id}`, data)
  },

  getUserMenus() {
    return request.get('/role-menu/user-menus')
  },

  delete(id) {
    return request.delete(`/menu/${id}`)
  }
}
