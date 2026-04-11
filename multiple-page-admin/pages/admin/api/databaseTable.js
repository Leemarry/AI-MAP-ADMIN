import sysRequest from '@/services/sysAxios'
import aiRequest from '@/services/aiAxios'

const mockIpList = ['192.168.1.100:3306', '192.168.1.101:5432', '192.168.1.102:1433', '192.168.1.103:3306']
const mockTableList = ['t_user_info', 't_order_info', 't_product_info', 't_category', 't_role']
const mockDatabaseList = ['user_db', 'order_db', 'product_db', 'system_db']
const mockOperatorList = ['中国移动', '中国联通', '中国电信']

export const databaseTableApi = {
  getPage(params = {}) {
    return sysRequest.get('/database-table/page', { params })
  },

  getById(id) {
    return sysRequest.get(`/database-table/${id}`)
  },

  create(data) {
    return sysRequest.post('/database-table', data)
  },

  delete(id) {
    return sysRequest.delete(`/database-table/${id}`)
  },

  generateTableStructure(data) {
    return aiRequest.post('/sql/generate', data)
  },

  getIpList() {
    return sysRequest.get('/database-table/ip-list')
  },

  getTableList() {
    return {
      code: 200,
      message: 'success',
      data: mockTableList
    }
  },

  getDatabaseList() {
    return {
      code: 200,
      message: 'success',
      data: mockDatabaseList
    }
  },

  getOperatorList() {
    return {
      code: 200,
      message: 'success',
      data: mockOperatorList
    }
  }
}
