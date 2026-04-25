// 获取认证请求头
const getAuthHeaders = () => {
  const headers = { 'Content-Type': 'application/json' }
  const token = localStorage.getItem('BUSINESS_TOKEN')
  if (token) headers['Authorization'] = `Bearer ${token}`
  return headers
}

// 执行 GET 请求
const getRequest = async (url) => {
  const response = await fetch(url, { method: 'GET', headers: getAuthHeaders(), credentials: 'include' })
  if (!response.ok) throw new Error(`Request failed with status ${response.status}`)
  const result = await response.json()
  if (result.code !== 200) throw new Error(result.message || 'Request failed')
  return result.data
}

// 执行 POST 请求
const postRequest = async (url, body = {}) => {
  const response = await fetch(url, { method: 'POST', headers: getAuthHeaders(), credentials: 'include', body: JSON.stringify(body) })
  if (!response.ok) throw new Error(`Request failed with status ${response.status}`)
  const result = await response.json()
  if (result.code !== 200) throw new Error(result.message || 'Request failed')
  return result.data
}

// 执行 PUT 请求
const putRequest = async (url, body = {}) => {
  const response = await fetch(url, { method: 'PUT', headers: getAuthHeaders(), credentials: 'include', body: JSON.stringify(body) })
  if (!response.ok) throw new Error(`Request failed with status ${response.status}`)
  const result = await response.json()
  if (result.code !== 200) throw new Error(result.message || 'Request failed')
  return result.data
}

// 执行 DELETE 请求
const deleteRequest = async (url) => {
  const response = await fetch(url, { method: 'DELETE', headers: getAuthHeaders(), credentials: 'include' })
  if (!response.ok) throw new Error(`Request failed with status ${response.status}`)
  const result = await response.json()
  if (result.code !== 200) throw new Error(result.message || 'Request failed')
  return result.data
}

export const chatApi = {
  // 流式聊天
  streamChat(message, threadId) {
    const params = new URLSearchParams({ message })
    if (threadId) params.append('threadId', threadId)
    const url = `/ai/chat/stream?${params.toString()}`

    return {
      async *stream() {
        const response = await fetch(url, { method: 'GET', headers: getAuthHeaders(), credentials: 'include' })
        if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`)

        const reader = response.body.getReader()
        const decoder = new TextDecoder()
        try {
          while (true) {
            const { done, value } = await reader.read()
            if (done) break
            yield decoder.decode(value, { stream: true })
          }
        } finally {
          reader.releaseLock()
        }
      }
    }
  },

  // 获取会话列表
  async getThreads() {
    return getRequest('/ai/chat-sessions')
  },

  // 获取新会话ID
  async getNewThreadId() {
    return getRequest('/ai/chat-sessions/new-thread-id')
  },

  // 创建新会话
  async createThread(name = '新对话', threadId = null) {
    const body = { name }
    if (threadId) body.id = threadId
    return postRequest('/ai/chat-sessions', body)
  },

  // 更新会话名称
  async updateThreadName(threadId, name) {
    return putRequest(`/ai/chat-sessions/${threadId}/name`, { name })
  },

  // 删除会话
  async deleteThread(threadId) {
    return deleteRequest(`/ai/chat-sessions/${threadId}`)
  },

  // 切换置顶
  async togglePin(threadId) {
    return putRequest(`/ai/chat-sessions/${threadId}/toggle-pin`)
  },

  // 获取聊天历史
  async getChatHistory(threadId) {
    return getRequest(`/ai/chat-sessions/${threadId}/history`)
  }
}
