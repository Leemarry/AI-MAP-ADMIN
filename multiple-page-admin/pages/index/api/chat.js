// 获取认证请求头，添加 Bearer Token
const getAuthHeaders = () => {
  const headers = { 'Content-Type': 'application/json' }
  const token = localStorage.getItem('BUSINESS_TOKEN')
  if (token) headers['Authorization'] = `Bearer ${token}`
  return headers
}

// 执行 GET 请求，统一处理响应格式
const getRequest = async (url) => {
  const response = await fetch(url, { method: 'GET', headers: getAuthHeaders(), credentials: 'include' })
  if (!response.ok) throw new Error(`Request failed with status ${response.status}`)
  const result = await response.json()
  if (result.code !== 200) throw new Error(result.message || 'Request failed')
  return result.data
}

// 执行 POST 请求，统一处理响应格式
const postRequest = async (url, body = {}) => {
  const response = await fetch(url, { method: 'POST', headers: getAuthHeaders(), credentials: 'include', body: JSON.stringify(body) })
  if (!response.ok) throw new Error(`Request failed with status ${response.status}`)
  const result = await response.json()
  if (result.code !== 200) throw new Error(result.message || 'Request failed')
  return result.data
}

// 执行 PUT 请求，统一处理响应格式
const putRequest = async (url, body = {}) => {
  const response = await fetch(url, { method: 'PUT', headers: getAuthHeaders(), credentials: 'include', body: JSON.stringify(body) })
  if (!response.ok) throw new Error(`Request failed with status ${response.status}`)
  const result = await response.json()
  if (result.code !== 200) throw new Error(result.message || 'Request failed')
  return result.data
}

// 执行 DELETE 请求，统一处理响应格式
const deleteRequest = async (url) => {
  const response = await fetch(url, { method: 'DELETE', headers: getAuthHeaders(), credentials: 'include' })
  if (!response.ok) throw new Error(`Request failed with status ${response.status}`)
  const result = await response.json()
  if (result.code !== 200) throw new Error(result.message || 'Request failed')
  return result.data
}

export const chatApi = {
  /**
   * 流式聊天 - 返回标准 SSE 格式的 JSON 对象流
   * 后端返回格式: data:{"messageType":"ASSISTANT_STREAMING","textContent":"...","reasoningContent":"..."}\n\n
   * @param {string} message - 用户消息
   * @param {string} threadId - 会话 ID
   * @param {Object} metadata - 元数据（thinking, baiduBaike 等开关）
   * @returns {Object} 包含 async generator stream() 方法的对象
   */
  streamChat(message, threadId, metadata = {}) {
    const url = `/ai/chat/stream`
    const body = { message, threadId, metadata }

    return {
      /**
       * SSE 流式生成器 - 解析标准 SSE 格式并逐个 yield JSON 对象
       * @yields {Object} 解析后的 SSE event data 对象
       */
      async *stream() {
        const response = await fetch(url, { method: 'POST', headers: getAuthHeaders(), credentials: 'include', body: JSON.stringify(body) })
        if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`)

        const reader = response.body.getReader()
        const decoder = new TextDecoder()
        // 缓冲区，用于累积跨 chunk 的不完整 SSE 事件
        let buffer = ''
        try {
          while (true) {
            const { done, value } = await reader.read()
            if (done) break
            buffer += decoder.decode(value, { stream: true })
            // 按 \n\n 分割完整的 SSE 事件
            const parts = buffer.split('\n\n')
            // 最后一个 part 可能是不完整的，保留到下次处理
            buffer = parts.pop()
            for (const part of parts) {
              const lines = part.split('\n')
              let eventType = null
              let jsonStr = null
              for (const line of lines) {
                // 跳过 SSE 注释行
                if (line.startsWith(':')) continue
                // 捕获 event 类型
                if (line.startsWith('event:')) {
                  eventType = line.slice(6).trim()
                }
                // 提取 data: 后面的 JSON 字符串
                if (line.startsWith('data:')) {
                  jsonStr = line.slice(5).trim()
                }
              }
              // 如果有 data 数据，解析并附加 event 类型后 yield
              if (jsonStr) {
                try {
                  const parsed = JSON.parse(jsonStr)
                  if (eventType) {
                    parsed._sseEvent = eventType
                  }
                  yield parsed
                } catch (e) {
                  // JSON 解析失败，静默跳过
                  continue
                }
              }
            }
          }
          // 处理流结束后缓冲区中可能残留的最后一条数据
          if (buffer.trim()) {
            const lines = buffer.split('\n')
            let eventType = null
            let jsonStr = null
            for (const line of lines) {
              if (line.startsWith(':')) continue
              if (line.startsWith('event:')) {
                eventType = line.slice(6).trim()
              }
              if (line.startsWith('data:')) {
                jsonStr = line.slice(5).trim()
              }
            }
            if (jsonStr) {
              try {
                const parsed = JSON.parse(jsonStr)
                if (eventType) {
                  parsed._sseEvent = eventType
                }
                yield parsed
              } catch (e) {
                // JSON 解析失败，静默跳过
              }
            }
          }
        } finally {
          reader.releaseLock()
        }
      }
    }
  },

  /**
   * 获取所有会话列表
   * @returns {Promise<Array>} 会话列表
   */
  async getThreads() {
    return getRequest('/ai/chat-sessions')
  },

  /**
   * 获取新的会话 ID（雪花 ID）
   * @returns {Promise<number>} 雪花 ID
   */
  async getNewThreadId() {
    return getRequest('/ai/chat-sessions/new-thread-id')
  },

  /**
   * 创建新会话
   * @param {string} name - 会话名称
   * @param {number|null} threadId - 指定会话 ID（可选，用于复用预生成的 ID）
   * @returns {Promise<Object>} 创建的会话对象
   */
  async createThread(name = '新对话', threadId = null) {
    const body = { name }
    if (threadId) body.id = threadId
    return postRequest('/ai/chat-sessions', body)
  },

  /**
   * 更新会话名称
   * @param {string} threadId - 会话 ID
   * @param {string} name - 新名称
   * @returns {Promise<Object>} 更新后的会话对象
   */
  async updateThreadName(threadId, name) {
    return putRequest(`/ai/chat-sessions/${threadId}/name`, { name })
  },

  /**
   * 删除会话
   * @param {string} threadId - 会话 ID
   * @returns {Promise<Object>} 删除结果
   */
  async deleteThread(threadId) {
    return deleteRequest(`/ai/chat-sessions/${threadId}`)
  },

  /**
   * 切换会话置顶状态
   * @param {string} threadId - 会话 ID
   * @returns {Promise<Object>} 更新后的会话对象
   */
  async togglePin(threadId) {
    return putRequest(`/ai/chat-sessions/${threadId}/toggle-pin`)
  },

  /**
   * 获取聊天历史记录（统一格式接口）
   * @param {string} threadId - 会话 ID
   * @returns {Promise<Object>} 包含 messages 数组的历史记录对象
   */
  async getChatHistory(threadId) {
    return getRequest(`/ai/chat-sessions/history/${threadId}`)
  }
}
