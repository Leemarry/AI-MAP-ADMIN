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
  }
}
