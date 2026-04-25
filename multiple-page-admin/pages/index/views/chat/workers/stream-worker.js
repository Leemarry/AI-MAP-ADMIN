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
 */

// 文本拼接缓冲区
let textBuffer = ''
let reasoningBuffer = ''

/**
 * 处理 SSE 原始数据
 * @param {string} rawData - SSE 原始数据字符串
 */
const processStreamData = (rawData) => {
  try {
    // 解析 JSON
    const data = JSON.parse(rawData)
    const { messageType } = data

    if (messageType === 'ASSISTANT_STREAMING') {
      // 拼接文本内容
      if (data.textContent) {
        textBuffer += data.textContent
      }
      // 拼接思考内容
      if (data.reasoningContent) {
        reasoningBuffer += data.reasoningContent
      }

      // 发送处理后的数据到主线程
      self.postMessage({
        type: 'STREAM_UPDATE',
        result: {
          messageType: 'ASSISTANT_STREAMING',
          textContent: data.textContent || '',
          reasoningContent: data.reasoningContent || '',
          accumulatedText: textBuffer,
          accumulatedReasoning: reasoningBuffer,
          thinkingFinished: textBuffer.length > 0,
          timestamp: data.timestamp || Date.now()
        }
      })
    } else if (messageType === 'ASSISTANT_FINISHED') {
      // 完成状态
      if (data.textContent) {
        textBuffer += data.textContent
      }
      if (data.reasoningContent) {
        reasoningBuffer += data.reasoningContent
      }

      self.postMessage({
        type: 'STREAM_UPDATE',
        result: {
          messageType: 'ASSISTANT_FINISHED',
          textContent: data.textContent || '',
          reasoningContent: data.reasoningContent || '',
          accumulatedText: textBuffer,
          accumulatedReasoning: reasoningBuffer,
          thinkingFinished: true,
          timestamp: data.timestamp || Date.now()
        }
      })

      self.postMessage({ type: 'STREAM_COMPLETE' })
    } else if (messageType === 'TOOL_CALL') {
      // 工具调用
      self.postMessage({
        type: 'STREAM_UPDATE',
        result: {
          messageType: 'TOOL_CALL',
          toolCalls: data.toolCalls || [],
          timestamp: data.timestamp || Date.now()
        }
      })
    } else if (messageType === 'TOOL_RESULT') {
      // 工具结果
      self.postMessage({
        type: 'STREAM_UPDATE',
        result: {
          messageType: 'TOOL_RESULT',
          toolResults: data.toolResults || [],
          timestamp: data.timestamp || Date.now()
        }
      })
    }
  } catch (error) {
    // JSON 解析失败，发送错误信息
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
