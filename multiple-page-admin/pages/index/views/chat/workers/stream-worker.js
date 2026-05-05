/**
 * 流式输出 WebWorker
 * 负责：SSE 数据接收、文本拼接、JSON 解析、数据预处理
 * 主线程仅负责：UI 渲染、响应式更新、DOM 操作
 * 
 * 通信协议：
 * 主线程 → Worker: { type: 'PROCESS_STREAM', data: rawData }
 * Worker → 主线程: { type: 'STREAM_UPDATE', result: processedData }
 * Worker → 主线程: { type: 'STREAM_ERROR', error: errorMsg }
 * Worker → 主线程: { type: 'STREAM_COMPLETE' }
 * Worker → 主线程: { type: 'EXPERT_MODE_DATA', event: string, textContent: string }  // 专家模式结构化数据
 */

// 文本拼接缓冲区
let textBuffer = ''
let reasoningBuffer = ''
let lastAgentName = ''

const processStreamData = (rawData) => {
  try {
    const data = JSON.parse(rawData)
    const { messageType } = data
    const agentName = data.agentName || ''

    if (messageType === 'ASSISTANT_STREAMING') {
      if (data.textContent) {
        textBuffer += data.textContent
      }
      if (data.reasoningContent) {
        reasoningBuffer += data.reasoningContent
      }

      const agentChanged = agentName && lastAgentName && agentName !== lastAgentName
      if (agentName) lastAgentName = agentName

      self.postMessage({
        type: 'STREAM_UPDATE',
        result: {
          messageType: 'ASSISTANT_STREAMING',
          textContent: data.textContent || '',
          reasoningContent: data.reasoningContent || '',
          accumulatedText: textBuffer,
          accumulatedReasoning: reasoningBuffer,
          thinkingFinished: textBuffer.length > 0,
          agentName: agentName,
          agentChanged: agentChanged,
          timestamp: data.timestamp || Date.now()
        }
      })
    } else if (messageType === 'ASSISTANT_FINISHED') {
      if (data.textContent) {
        textBuffer += data.textContent
      }
      if (data.reasoningContent) {
        reasoningBuffer += data.reasoningContent
      }

      if (agentName) lastAgentName = agentName

      self.postMessage({
        type: 'STREAM_UPDATE',
        result: {
          messageType: 'ASSISTANT_FINISHED',
          textContent: data.textContent || '',
          reasoningContent: data.reasoningContent || '',
          accumulatedText: textBuffer,
          accumulatedReasoning: reasoningBuffer,
          thinkingFinished: true,
          agentName: agentName,
          timestamp: data.timestamp || Date.now()
        }
      })

      // 专家模式数据：通过 SSE event 类型标记，独立发送供模式处理器使用
      if (data._sseEvent && data._sseEvent.startsWith('expert-mode-')) {
        self.postMessage({
          type: 'EXPERT_MODE_DATA',
          event: data._sseEvent,
          textContent: data.textContent || ''
        })
      }

      self.postMessage({ type: 'STREAM_COMPLETE' })
    } else if (messageType === 'TOOL_CALL') {
      self.postMessage({
        type: 'STREAM_UPDATE',
        result: {
          messageType: 'TOOL_CALL',
          toolCalls: data.toolCalls || [],
          agentName: agentName,
          timestamp: data.timestamp || Date.now()
        }
      })
    } else if (messageType === 'TOOL_RESULT') {
      self.postMessage({
        type: 'STREAM_UPDATE',
        result: {
          messageType: 'TOOL_RESULT',
          toolResults: data.toolResults || [],
          agentName: agentName,
          timestamp: data.timestamp || Date.now()
        }
      })
    }
  } catch (error) {
    self.postMessage({
      type: 'STREAM_ERROR',
      error: error.message,
      rawData: rawData
    })
  }
}

/**
 * 重置 Worker 状态（用于新对话）
 */
const resetWorker = () => {
  textBuffer = ''
  reasoningBuffer = ''
  lastAgentName = ''
}

/**
 * 监听主线程消息
 */
self.onmessage = (e) => {
  const { type, data } = e.data

  switch (type) {
    case 'PROCESS_STREAM':
      processStreamData(data)
      break
    case 'RESET':
      resetWorker()
      break
    case 'STREAM_END':
      // 流结束，通知主线程（不发送 STREAM_COMPLETE，因为前端已经知道流结束了）
      // 这个类型可以忽略，前端会根据 for-await 结束来判断流结束
      break
    default:
      console.warn('[StreamWorker] Unknown message type:', type)
  }
}

console.log('[StreamWorker] Worker initialized')
