import request from '@/services/userAxios'

export const companyMenuApi = {
  assign(data) {
    return request.post('/company-menu/assign', data)
  },
  getByCompanyId(companyId) {
    return request.get(`/company-menu/company/${companyId}`)
  }
}
