import { matchRule } from '../utils/ruleMatcher.js'

const API_CONFIG = {
  useMock: false,
  baseUrl: '/api',
  endpoints: {
    chat: '/chat',
    geojsonProcess: '/geojson/process'
  },
  timeout: 30000
}

export const apiConfig = API_CONFIG

export const setApiConfig = (config) => {
  Object.assign(API_CONFIG, config)
}

export const setMockMode = (enabled) => {
  API_CONFIG.useMock = enabled
}

const mockChatApi = async (message) => {
  const rule = matchRule(message)
  
  if (!rule) {
    return {
      reply: '抱歉，我暂时无法理解您的问题，请尝试其他查询。',
      actions: []
    }
  }
  
  return {
    reply: rule.response.reply,
    actions: rule.response.actions
  }
}

const realChatApi = async (message) => {
  const response = await fetch(`${API_CONFIG.baseUrl}${API_CONFIG.endpoints.chat}`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ query: message })
  })
  
  if (!response.ok) {
    throw new Error(`API request failed: ${response.status}`)
  }
  
  const result = await response.json()
  
  if (!result || result.code !== 200) {
    throw new Error(result?.message || 'API request failed')
  }
  
  return result.data
}

export const sendChatMessage = async (message) => {
  if (!message) {
    throw new Error('Message cannot be empty')
  }
  
  if (API_CONFIG.useMock) {
    return await mockChatApi(message)
  } else {
    return await realChatApi(message)
  }
}

export const processGeoJson = async (data, mode = 'process') => {
  const response = await fetch(`${API_CONFIG.baseUrl}${API_CONFIG.endpoints.geojsonProcess}`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ data, mode })
  })
  
  if (!response.ok) {
    throw new Error(`API request failed: ${response.status}`)
  }
  
  const result = await response.json()
  
  if (!result || result.code !== 200) {
    throw new Error(result?.message || 'API request failed')
  }
  
  return result.data
}

export const chatService = {
  send: sendChatMessage,
  config: apiConfig,
  setConfig: setApiConfig,
  setMockMode: setMockMode
}

export default chatService
