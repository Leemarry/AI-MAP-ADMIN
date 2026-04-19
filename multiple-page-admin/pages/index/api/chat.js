export const chatApi = {
  streamChat(message, threadId) {
    const token = localStorage.getItem('BUSINESS_TOKEN')
    const headers = {
      'Content-Type': 'application/json'
    }

    if (token) {
      headers['Authorization'] = `Bearer ${token}`
    }

    const params = new URLSearchParams({
      message: message
    })

    if (threadId) {
      params.append('threadId', threadId)
    }

    const url = `/ai/chat/stream?${params.toString()}`

    return {
      async *stream() {
        const response = await fetch(url, {
          method: 'GET',
          headers,
          credentials: 'include'
        })

        if (!response.ok) {
          throw new Error(`HTTP error! status: ${response.status}`)
        }

        const reader = response.body.getReader()
        const decoder = new TextDecoder()

        try {
          while (true) {
            const { done, value } = await reader.read()
            if (done) break

            const chunk = decoder.decode(value, { stream: true })
            yield chunk
          }
        } finally {
          reader.releaseLock()
        }
      }
    }
  },

  // 获取会话列表
  async getThreads() {
    const token = localStorage.getItem('BUSINESS_TOKEN')
    const headers = { 'Content-Type': 'application/json' }
    if (token) {
      headers['Authorization'] = `Bearer ${token}`
    }
    const response = await fetch('/ai/chat-sessions', {
      method: 'GET',
      headers,
      credentials: 'include'
    })
    if (!response.ok) throw new Error('Failed to get threads')
    const result = await response.json()
    if (result.code !== 200) throw new Error(result.message || 'Failed to get threads')
      console.log(result.data)
    return result.data
  },

  // 获取新的雪花ID
  async getNewThreadId() {
    const token = localStorage.getItem('BUSINESS_TOKEN')
    const headers = { 'Content-Type': 'application/json' }
    if (token) {
      headers['Authorization'] = `Bearer ${token}`
    }
    const response = await fetch('/ai/chat-sessions/new-thread-id', {
      method: 'GET',
      headers,
      credentials: 'include'
    })
    if (!response.ok) throw new Error('Failed to get new thread id')
    const result = await response.json()
    if (result.code !== 200) throw new Error(result.message || 'Failed to get new thread id')
    return result.data
  },

  // 创建新会话
  async createThread(name = '新对话', threadId = null) {
    const token = localStorage.getItem('BUSINESS_TOKEN')
    const headers = { 'Content-Type': 'application/json' }
    if (token) {
      headers['Authorization'] = `Bearer ${token}`
    }
    const requestBody = { name }
    if (threadId) {
      requestBody.id = threadId
    }
    const response = await fetch('/ai/chat-sessions', {
      method: 'POST',
      headers,
      credentials: 'include',
      body: JSON.stringify(requestBody)
    })
    if (!response.ok) throw new Error('Failed to create thread')
    const result = await response.json()
    if (result.code !== 200) throw new Error(result.message || 'Failed to create thread')
    return result.data
  },

  // 更新会话名称
  async updateThreadName(threadId, name) {
    const token = localStorage.getItem('BUSINESS_TOKEN')
    const headers = { 'Content-Type': 'application/json' }
    if (token) {
      headers['Authorization'] = `Bearer ${token}`
    }
    const response = await fetch(`/ai/chat-sessions/${threadId}/name`, {
      method: 'PUT',
      headers,
      credentials: 'include',
      body: JSON.stringify({ name })
    })
    if (!response.ok) throw new Error('Failed to update thread name')
    const result = await response.json()
    if (result.code !== 200) throw new Error(result.message || 'Failed to update thread name')
    return result.data
  },

  // 删除会话
  async deleteThread(threadId) {
    const token = localStorage.getItem('BUSINESS_TOKEN')
    const headers = { 'Content-Type': 'application/json' }
    if (token) {
      headers['Authorization'] = `Bearer ${token}`
    }
    const response = await fetch(`/ai/chat-sessions/${threadId}`, {
      method: 'DELETE',
      headers,
      credentials: 'include'
    })
    if (!response.ok) throw new Error('Failed to delete thread')
    const result = await response.json()
    if (result.code !== 200) throw new Error(result.message || 'Failed to delete thread')
    return result.data
  },

  // 切换置顶
  async togglePin(threadId) {
    const token = localStorage.getItem('BUSINESS_TOKEN')
    const headers = { 'Content-Type': 'application/json' }
    if (token) {
      headers['Authorization'] = `Bearer ${token}`
    }
    const response = await fetch(`/ai/chat-sessions/${threadId}/toggle-pin`, {
      method: 'PUT',
      headers,
      credentials: 'include'
    })
    if (!response.ok) throw new Error('Failed to toggle pin')
    const result = await response.json()
    if (result.code !== 200) throw new Error(result.message || 'Failed to toggle pin')
    return result.data
  },

  // 获取聊天历史记录
  async getChatHistory(threadId) {
    const token = localStorage.getItem('BUSINESS_TOKEN')
    const headers = { 'Content-Type': 'application/json' }
    if (token) {
      headers['Authorization'] = `Bearer ${token}`
    }
    const response = await fetch(`/ai/chat-sessions/${threadId}/history`, {
      method: 'GET',
      headers,
      credentials: 'include'
    })
    if (!response.ok) throw new Error('Failed to get chat history')
    const result = await response.json()
    if (result.code !== 200) throw new Error(result.message || 'Failed to get chat history')
    return result.data
  }
}
