import { ref } from 'vue'

/**
 * 流式更新缓冲池 - 暂存待更新的 msg 和 data
 * 对应优化策略第 1 条：SSE 流疯狂推送，所有流式更新包进 requestAnimationFrame
 */
export const streamUpdateBuffer = ref([])
let rafScheduled = false
let lastScrollRafId = null

/**
 * 使用 requestAnimationFrame 批量处理流式更新
 * 避免每次 SSE 推送都触发 Vue 响应式更新
 * 对应优化策略第 1 条
 * 
 * @param {Function} updateFn - 实际的更新函数，接收 (msg, data) 参数
 * @param {Function} scrollFn - 滚动函数
 */
export const scheduleStreamUpdate = (updateFn, scrollFn) => {
  if (rafScheduled) return
  rafScheduled = true
  
  requestAnimationFrame(() => {
    rafScheduled = false
    
    // 批量处理所有缓冲的更新
    const batch = streamUpdateBuffer.value.splice(0)
    for (const { msg, data } of batch) {
      updateFn(msg, data)
    }
    
    // 滚动到底部（也是 RAF 内执行）
    if (scrollFn) {
      scheduleScrollToBottom(scrollFn)
    }
  })
}

/**
 * 将数据推入缓冲池
 * @param {Object} msg - 消息对象
 * @param {Object} data - SSE event data
 */
export const pushToStreamBuffer = (msg, data) => {
  streamUpdateBuffer.value.push({ msg, data })
}

/**
 * 使用 RAF 节流滚动 - 只在屏幕刷新时滚动一次
 * 对应优化策略第 2 条：scrollToBottom 必须 RAF + 节流
 * 
 * @param {Function} scrollFn - 实际的滚动函数
 */
export const scheduleScrollToBottom = (scrollFn) => {
  if (lastScrollRafId !== null) return
  
  lastScrollRafId = requestAnimationFrame(() => {
    lastScrollRafId = null
    scrollFn()
  })
}

/**
 * 清空流式更新缓冲池
 */
export const clearStreamBuffer = () => {
  streamUpdateBuffer.value = []
  rafScheduled = false
  lastScrollRafId = null
}
