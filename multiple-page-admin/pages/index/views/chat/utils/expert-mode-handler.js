/**
 * 专家模式处理器
 * 根据 SSE event 类型（expert-mode-{模式名}）消费 textContent 中的 JSON 数据
 * 与聊天文本显示逻辑完全解耦
 */
import { executeMapActions } from './amap-action-handler'

/**
 * 处理专家模式数据
 * @param {string} sseEvent - SSE event 类型（如 expert-mode-MAP_MASTER）
 * @param {string} textContent - 完整的 JSON 字符串（专家模式下 textContent 包含完整结构化数据）
 * @param {Object} mapRef - 高德地图实例引用
 * @param {Function} onMapAction - 地图操作回调（如自动显示地图面板）
 */
export const handleExpertModeData = (sseEvent, textContent, mapRef, onMapAction) => {
  if (!sseEvent || !textContent) return

  // 从 event 类型中提取模式名：expert-mode-MAP_MASTER -> MAP_MASTER
  const mode = sseEvent.replace(/^expert-mode-/, '')

  try {
    const parsed = JSON.parse(textContent)

    switch (mode) {
      case 'MAP_MASTER':
        handleMapMaster(parsed, mapRef, onMapAction)
        break
      case 'SYSTEM_ADVISOR':
        // 系统顾问模式预留扩展
        handleSystemAdvisor(parsed, mapRef, onMapAction)
        break
      default:
        console.warn('[ExpertModeHandler] 未识别的专家模式:', mode)
    }
  } catch (error) {
    console.error('[ExpertModeHandler] 解析 textContent JSON 失败:', error)
  }
}

/**
 * 地图大师模式处理
 * 解析 ChatMapResponse 格式，提取 actions 执行地图操作
 */
const handleMapMaster = (data, mapRef, onMapAction) => {
  if (!mapRef) {
    console.warn('[ExpertModeHandler] 地图实例未就绪，跳过地图操作')
    return
  }

  const actions = data.actions || []
  if (actions.length > 0) {
    // 通知外部显示地图面板
    if (onMapAction) onMapAction(true)
    // 执行地图操作
    executeMapActions(mapRef, actions)
  }
}

/**
 * 系统顾问模式处理（预留扩展）
 */
const handleSystemAdvisor = (data, mapRef, onMapAction) => {
  // 预留：系统顾问模式的数据处理逻辑
  console.info('[ExpertModeHandler] 系统顾问模式暂未实现')
}

export default {
  handleExpertModeData
}
