<template>
  <div class="chat-view">
    <!-- 侧边栏 -->
    <div class="sidebar" :class="{ show: sidebarStore.sidebarOpen }" ref="sidebarRef">
      <div class="sidebar-content">
        <div class="product-header">
          <div class="avatar">
            <img src="https://picsum.photos/200/300" alt="豆包头像">
          </div>
          <div class="name">豆包</div>
        </div>

        <button class="new-chat-btn" @click="createNewChat">
          <span><i class="fa-solid fa-pencil"></i> 新对话</span>
          <span class="shortcut">Ctrl K</span>
        </button>

        <div class="history-section">
          <div class="history-title">历史对话</div>
          <div class="history-list" ref="historyListRef">
            <div
              v-for="thread in sortedThreads"
              :key="thread.id"
              class="history-item"
              :class="{ active: currentThreadId === thread.id }"
              :data-id="thread.id"
              @click="handleHistoryItemClick($event, thread)"
            >
              <div class="icon">
                <i :class="thread.pinned ? 'fa-solid fa-thumbtack pinned-icon' : 'fa-solid fa-message'"></i>
              </div>
              <div class="title" @dblclick="handleRename(thread)">
                {{ thread.name }}
              </div>
            <el-popover
              placement="right-end"
              :width="160"
              trigger="click"
              :teleported="true"
              popper-class="thread-action-popover"
            >
              <template #reference>
                <div class="more-btn">
                  <i class="fa-solid fa-ellipsis"></i>
                </div>
              </template>
              <div class="action-menu-list">
                <div class="action-menu-item" @click="handlePin(thread)">
                  <span><i :class="thread.pinned ? 'fa-solid fa-thumbtack-slash' : 'fa-solid fa-thumbtack'"></i></span>
                  {{ thread.pinned ? '取消置顶' : '置顶' }}
                </div>
                <div class="action-menu-item" @click="handleShare(thread)">
                  <span><i class="fa-solid fa-share"></i></span>
                  分享
                </div>
                <div class="action-menu-item" @click="handleRename(thread)">
                  <span><i class="fa-solid fa-pen"></i></span>
                  重命名
                </div>
                <div class="action-menu-item" @click="handleReport(thread)">
                  <span><i class="fa-solid fa-exclamation-triangle"></i></span>
                  举报
                </div>
                <div class="action-menu-item delete" @click="handleDelete(thread)">
                  <span><i class="fa-solid fa-trash-can"></i></span>
                  删除
                </div>
              </div>
            </el-popover>
            </div>
          </div>
        </div>

        <div class="user-footer">
          <div class="avatar">
            <img src="https://picsum.photos/200/300" alt="用户头像">
          </div>
          <div class="name">微斯人（IKUN）</div>
          <div class="arrow">
            <i class="fa-solid fa-chevron-right"></i>
          </div>
        </div>
      </div>
    </div>

    <!-- 内容区域 -->
    <div class="content-area" :class="{ 'with-map': mapVisible }">
      <!-- 主聊天区域 -->
      <div class="main-wrapper">
        <!-- 顶部导航 -->
        <div class="top-nav">
          <div class="nav-left">
            <button class="menu-btn" @click="toggleSidebar">
              <i class="fa-solid fa-bars"></i>
            </button>
            <button class="menu-btn" @click="createNewChat">
              <i class="fa-solid fa-plus"></i>
            </button>
          </div>
          <div class="nav-title">{{ currentThreadName }}</div>
          <button class="top-right-btn" @click="goBack">
            <i class="fa-solid fa-arrow-left"></i>
          </button>
        </div>

        <!-- 消息列表区域 - 使用 v-for 响应式渲染，不再操作 DOM -->
        <div class="chat-container" :class="{ show: hasMessages }" ref="chatContainerRef">
          <!-- 骨架屏 -->
          <div v-if="loadingHistory" class="skeleton-wrapper">
            <div class="skeleton-message skeleton-bot"></div>
            <div class="skeleton-message skeleton-user"></div>
            <div class="skeleton-message skeleton-bot"></div>
            <div class="skeleton-message skeleton-user"></div>
          </div>

          <!-- 消息列表 - 核心：使用 messageList 响应式数据 + v-for 渲染 -->
          <div
            v-for="msg in messageList"
            :key="msg.id"
            class="message-wrapper"
            :class="msg.type === 'user' ? 'message-user' : 'message-bot'"
          >
            <!-- 用户消息 -->
            <template v-if="msg.type === 'user'">
              <div class="message-bubble">{{ msg.textContent }}</div>
            </template>

            <!-- AI 助手消息 -->
            <template v-else>
              <div class="ai-message-wrapper">
                <!-- 智能体名称标签 -->
                <div v-if="msg.agentName" class="agent-label">
                  <i class="fa-solid fa-robot"></i>
                  <span>{{ getAgentDisplayName(msg.agentName) }}</span>
                </div>

                <!-- 思考内容折叠面板 -->
                <div v-if="msg.reasoningContent || msg.status === 'streaming'" class="collapsible-panel thinking-panel">
                  <div class="collapsible-header" @click="toggleCollapsed(msg, 'thinking')">
                    <i class="fa-solid fa-lightbulb"></i>
                    <span class="collapsible-title">{{ msg.thinkingFinished ? '已完成思考' : '思考中...' }}</span>
                    <i class="fa-solid fa-chevron-down arrow-icon" :class="{ rotated: !getCollapsedState(msg, 'thinking') }"></i>
                  </div>
                  <div class="collapsible-content" v-show="!getCollapsedState(msg, 'thinking')">
                    <div class="reasoning-text">{{ msg.reasoningContent || '' }}</div>
                  </div>
                </div>

                <!-- 工具调用折叠面板列表 -->
                <div
                  v-for="(tool, idx) in msg.toolCalls"
                  :key="'tool-' + idx"
                  class="collapsible-panel tool-panel"
                >
                  <div class="collapsible-header" @click="toggleCollapsed(msg, 'tool', idx)">
                    <i class="fa-solid fa-wrench"></i>
                    <span class="collapsible-title">已调用工具: {{ tool.function?.name || 'unknown' }}</span>
                    <i class="fa-solid fa-chevron-down arrow-icon" :class="{ rotated: !getCollapsedState(msg, 'tool', idx) }"></i>
                  </div>
                  <div class="collapsible-content" v-show="!getCollapsedState(msg, 'tool', idx)">
                    <pre>{{ tool.function?.arguments || '' }}</pre>
                  </div>
                </div>

                <!-- 工具结果折叠面板列表 -->
                <div
                  v-for="(result, idx) in msg.toolResults"
                  :key="'result-' + idx"
                  class="collapsible-panel tool-result-panel"
                >
                  <div class="collapsible-header" @click="toggleCollapsed(msg, 'result', idx)">
                    <i class="fa-solid fa-circle-check"></i>
                    <span class="collapsible-title">工具结果: {{ result.name || 'unknown' }}</span>
                    <i class="fa-solid fa-chevron-down arrow-icon" :class="{ rotated: !getCollapsedState(msg, 'result', idx) }"></i>
                  </div>
                  <div class="collapsible-content" v-show="!getCollapsedState(msg, 'result', idx)">
                    <pre>{{ typeof result.responseData === 'string' ? result.responseData : JSON.stringify(result.responseData, null, 2) }}</pre>
                  </div>
                </div>

                <!-- AI 正式回复内容（Markdown 渲染） -->
                <div
                  class="reply-content markdown-body"
                  v-if="msg.textContent"
                  v-html="renderMarkdown(msg.textContent)"
                ></div>

                <!-- 流式加载中状态 -->
                <div v-if="msg.status === 'streaming' && !msg.textContent && !msg.reasoningContent" class="loading-dots">
                  <span></span><span></span><span></span>
                </div>
              </div>
            </template>
          </div>
        </div>

        <!-- 空状态欢迎页 -->
        <div class="main-content" ref="emptyState" :class="{ hide: hasMessages }">
          <svg class="empty-icon" viewBox="0 0 24 24" fill="currentColor">
            <path d="M12 2L13.5 8.5L20 10L13.5 11.5L12 18L10.5 11.5L4 10L10.5 8.5L12 2Z"></path>
            <path d="M18 4L18.5 6L20 6.5L18.5 7L18 9L17.5 7L16 6.5L17.5 6L18 4Z"></path>
            <path d="M18 14L18.5 16L20 16.5L18.5 17L18 19L17.5 17L16 16.5L17.5 16L18 14Z"></path>
          </svg>
          <div class="welcome-title">欢迎回来!</div>
          <div class="welcome-desc">你可以继续之前的对话，也可以开始新的对话。</div>
        </div>

        <!-- 输入区域 -->
        <div class="input-area">
          <div class="input-card" :class="{ focused: isInputFocused }">
            <div class="input-top">
              <textarea
                ref="inputBox"
                class="message-input"
                placeholder="给 Chatmoe 发送消息"
                rows="1"
                @input="handleInput"
                @keydown="handleKeypress"
                @focus="isInputFocused = true"
                @blur="isInputFocused = false"
              ></textarea>
            </div>
            <div class="input-bottom">
              <div class="toolbar-left">
                <button class="toolbar-btn" title="相机">
                  <i class="fa-solid fa-camera"></i>
                </button>
                <button class="toolbar-btn" title="链接">
                  <i class="fa-solid fa-link"></i>
                </button>
                <button class="toolbar-btn tag-btn" title="深度思考" @click="thinkingEnabled = !thinkingEnabled" :class="{ active: thinkingEnabled }">
                <i class="fa-solid fa-brain"></i><span>深度思考</span>
                </button>
                <button class="toolbar-btn tag-btn" title="百度百科" @click="baiduBaikeEnabled = !baiduBaikeEnabled" :class="{ active: baiduBaikeEnabled }">
                 <i class="fa-solid fa-book-atlas"></i><span>百度百科</span>
                </button>
                <ExpertModeSelector v-model="expertMode" :options="expertOptions" />
              </div>
              <div class="toolbar-right">
                <div class="switch-btns" ref="rightIcons" v-if="!isRecording">
                  <button class="toolbar-btn" title="语音" @click="toggleVoiceRecording">
                    <i class="fa-solid fa-microphone"></i>
                  </button>
                  <button class="toolbar-btn" title="更多">
                    <i class="fa-solid fa-ellipsis"></i>
                  </button>
                </div>
                <div v-if="isRecording">
                  <button class="toolbar-btn recording-btn" title="点击停止录入并发送" @click="toggleVoiceRecording">
                    <i class="fa-solid fa-ellipsis"></i>
                  </button>
                </div>
                <button class="toolbar-btn send-btn" ref="sendBtn" v-show="!isRecording && hasText" @click="sendMessage" title="发送">
                  <i class="fa-solid fa-arrow-up"></i>
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 地图面板 -->
      <div class="map-panel" v-if="mapVisible">
        <MapContainer ref="mapContainerRef" />
      </div>
    </div>

    <!-- 地图切换按钮 -->
    <button class="map-toggle-btn" @click="toggleMap" title="地图">
      <i :class="mapVisible ? 'fa-solid fa-xmark' : 'fa-solid fa-map'"></i>
    </button>
  </div>
</template>

<script setup>
// ============================================================
// 依赖引入
// ============================================================
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { useChatSidebarStore } from '../../stores/chatSidebar'
import { chatApi } from '../../api/chat'
import { ElMessageBox } from 'element-plus'
import { md, renderMarkdown, clearMarkdownCache, markdownCache } from './utils/markdown-renderer'
import {
  streamUpdateBuffer,
  scheduleStreamUpdate,
  pushToStreamBuffer,
  scheduleScrollToBottom,
  clearStreamBuffer
} from './utils/raf-throttle'
import './styles/markdown-styles.css'
import StreamWorker from './workers/stream-worker.js?worker'
import MapContainer from './components/MapContainer.vue'
import ExpertModeSelector from './components/ExpertModeSelector.vue'
import { handleExpertModeData } from './utils/expert-mode-handler'

// ============================================================
// WebWorker 管理
// ============================================================
let streamWorker = null
let workerMessageHandler = null

/**
 * 初始化 WebWorker
 */
const initStreamWorker = () => {
  if (!streamWorker) {
    streamWorker = new StreamWorker()
    
    workerMessageHandler = (e) => {
      const { type, result, error } = e.data
      
      switch (type) {
        case 'STREAM_UPDATE':
          if (result.agentChanged && currentAssistantMsg.value) {
            currentAssistantMsg.value.status = 'finished'
            const newMsg = createEmptyAssistantMsg(result.agentName)
            messageList.value.push(newMsg)
            currentAssistantMsg.value = newMsg
          } else if (result.agentName && currentAssistantMsg.value && !currentAssistantMsg.value.agentName) {
            currentAssistantMsg.value.agentName = result.agentName
          }
          pushToStreamBuffer(currentAssistantMsg.value, result)
          scheduleStreamUpdate(updateAssistantMsg, scrollToBottom)
          break
        case 'STREAM_COMPLETE':
          if (currentAssistantMsg.value) {
            currentAssistantMsg.value.status = 'finished'
          }
          break
        case 'STREAM_ERROR':
          console.error('[StreamWorker] Error:', error)
          break
        case 'EXPERT_MODE_DATA':
          // 专家模式数据，通过 SSE event 类型标记模式，textContent 包含完整 JSON
          if (mapContainerRef.value) {
            const mapInstance = mapContainerRef.value.getMapInstance()
            handleExpertModeData(
              e.data.event,
              e.data.textContent,
              mapInstance,
              (showMap) => { if (showMap) mapVisible.value = true }
            )
          }
          break
      }
    }
    
    streamWorker.addEventListener('message', workerMessageHandler)
  }
}

/**
 * 当前助手消息引用（用于 Worker 回调）
 */
const currentAssistantMsg = ref(null)

/**
 * 销毁 WebWorker
 */
const destroyStreamWorker = () => {
  if (streamWorker) {
    streamWorker.removeEventListener('message', workerMessageHandler)
    streamWorker.terminate()
    streamWorker = null
    workerMessageHandler = null
    currentAssistantMsg.value = null
  }
}

/**
 * 重置 WebWorker 状态
 */
const resetStreamWorker = () => {
  if (streamWorker) {
    streamWorker.postMessage({ type: 'RESET' })
  }
}

// ============================================================
// Ref 定义
// ============================================================
const router = useRouter()
const sidebarStore = useChatSidebarStore()

// DOM refs（旧有，保留用于兼容）
const chatContainerRef = ref(null)
const mapContainerRef = ref(null)
const emptyState = ref(null)
const inputBox = ref(null)
const rightIcons = ref(null)
const sendBtn = ref(null)
const isInputFocused = ref(false)
const isRecording = ref(false)
const hasText = ref(false)

// 语音识别相关状态
let speechRecognition = null
let isRecordingActive = false
let finalText = ''

// 会话相关状态
const currentThreadId = ref(null)
const threads = ref([])
const hasMessages = ref(false)
const tempThreadId = ref(null)
const isTempIdUsed = ref(false)
const thinkingEnabled = ref(false)
const baiduBaikeEnabled = ref(false)
const expertMode = ref(null)
const expertOptions = [
  { label: '地图大师', value: 'MAP_MASTER', icon: 'fa-solid fa-map-location-dot' },
  { label: '系统顾问', value: 'SYSTEM_ADVISOR', icon: 'fa-solid fa-server' }
]
const loadingHistory = ref(false)
const mapVisible = ref(false)

const toggleMap = () => {
  mapVisible.value = !mapVisible.value
}

// ============================================================
// 响应式消息列表 - 核心数据驱动方案
// messageList 中每个元素结构：
// {
//   id: string,              // 唯一标识
//   type: 'user' | 'assistant',
//   agentName: string,       // 智能体名称（仅 assistant 类型）
//   textContent: string,     // 正式回复文本
//   reasoningContent: string, // 思考内容
//   thinkingFinished: boolean, // 思考是否完成
//   toolCalls: Array,        // 工具调用列表
//   toolResults: Array,      // 工具结果列表
//   status: 'streaming' | 'finished',
//   collapsedKeys: Set       // 折叠状态 Map，key 为 'thinking' | 'tool-{idx}' | 'result-{idx}'
// }

const AGENT_DISPLAY_NAMES = {
  'chat_agent': '智能助手',
  'chat_dynamic_agent': '智能助手',
  'map_check_agent': '地图校验',
  'map_response_agent': '地图响应',
  'map_master_workflow': '地图大师',
  'gaode_mcp_agent': '地图助手',
  'system_advisor_agent': '系统顾问'
}

const getAgentDisplayName = (agentName) => {
  return AGENT_DISPLAY_NAMES[agentName] || agentName || '智能助手'
}
// ============================================================
const messageList = ref([])

let messageIdCounter = 0
const generateMsgId = () => `msg-${++messageIdCounter}-${Date.now()}`

// ============================================================
// 计算属性
// ============================================================

// 会话列表排序（置顶优先，按时间倒序）
const sortedThreads = computed(() => {
  return [...threads.value].sort((a, b) => {
    if (a.pinned !== b.pinned) {
      return b.pinned ? 1 : -1
    }
    const dateA = new Date(a.createdAt).getTime()
    const dateB = new Date(b.createdAt).getTime()
    return dateB - dateA
  })
})

// 当前会话名称
const currentThreadName = computed(() => {
  const thread = threads.value.find(t => t.id === currentThreadId.value)
  return thread ? thread.name : '新对话'
})

// ============================================================
// 工具函数
// ============================================================

/**
 * 切换折叠状态（Vue 响应式版本）
 * @param {Object} msg - 消息对象
 * @param {string} panelType - 面板类型：'thinking' | 'tool' | 'result'
 * @param {number} panelIdx - 工具/结果面板索引
 */
const toggleCollapsed = (msg, panelType, panelIdx = 0) => {
  let key = panelType === 'thinking' ? 'thinking' : `${panelType}-${panelIdx}`
  if (!msg.collapsedKeys) {
    msg.collapsedKeys = new Map()
  }
  console.log("toggleCollapsed", key, msg.collapsedKeys);
  
  const current = msg.collapsedKeys.get(key)
  msg.collapsedKeys.set(key, !current)
}

/**
 * 获取指定面板的折叠状态
 * @param {Object} msg - 消息对象
 * @param {string} panelType - 面板类型
 * @param {number} panelIdx - 面板索引
 * @returns {boolean} true 表示折叠，false 表示展开
 */
const getCollapsedState = (msg, panelType, panelIdx = 0) => {
  const key = panelType === 'thinking' ? 'thinking' : `${panelType}-${panelIdx}`
  if (!msg.collapsedKeys) {
    msg.collapsedKeys = new Map()
  }
  const state = msg.collapsedKeys.get(key)
  return state !== undefined ? state : true
}

/**
 * 创建空的助手消息对象（用于流式更新）
 * @returns {Object} 助手消息对象
 */
const createEmptyAssistantMsg = (agentName = '') => ({
  id: generateMsgId(),
  type: 'assistant',
  agentName: agentName,
  textContent: '',
  reasoningContent: '',
  thinkingFinished: false,
  toolCalls: [],
  toolResults: [],
  status: 'streaming',
  collapsedKeys: new Map([['thinking', true]])
})

/**
 * 根据 SSE event data 更新助手消息（响应式）
 * @param {Object} msg - 助手消息对象
 * @param {Object} data - SSE event data
 */
const updateAssistantMsg = (msg, data) => {
  const { messageType } = data

  if (messageType === 'ASSISTANT_STREAMING') {
    // 更新思考内容
    if (data.reasoningContent) {
      msg.reasoningContent += data.reasoningContent
    }
    // 更新正式回复文本
    if (data.textContent) {
      msg.textContent += data.textContent
            msg.thinkingFinished = true
    }
  } else if (messageType === 'ASSISTANT_FINISHED') {
    // 完成状态
    msg.status = 'finished'
    if (data.textContent) {
      msg.textContent += data.textContent
    }
    if (data.reasoningContent) {
      msg.reasoningContent += data.reasoningContent
      msg.thinkingFinished = true
    }
  } else if (messageType === 'TOOL_CALL') {
    // 添加工具调用
    if (data.toolCalls && data.toolCalls.length > 0) {
      data.toolCalls.forEach((tc, idx) => {
        msg.toolCalls.push(tc)
        // 新工具面板默认折叠
        msg.collapsedKeys.set(`tool-${msg.toolCalls.length - 1}`, true)
      })
    }
  } else if (messageType === 'TOOL_RESULT') {
    // 添加工具结果
    if (data.toolResults && data.toolResults.length > 0) {
      data.toolResults.forEach((tr, idx) => {
        msg.toolResults.push(tr)
        // 新结果面板默认折叠
        msg.collapsedKeys.set(`result-${msg.toolResults.length - 1}`, true)
      })
    }
  }
}

// ============================================================
// 侧边栏与导航
// ============================================================

/**
 * 切换侧边栏显示状态
 */
const toggleSidebar = () => {
  sidebarStore.toggle()
}

/**
 * 返回上一页或跳转首页
 */
const goBack = () => {
  if (window.history.length > 1) {
    router.back()
  } else {
    router.push('/')
  }
}

// ============================================================
// 输入框处理
// ============================================================

/**
 * 更新发送按钮可见性
 */
const updateButtonVisibility = () => {
  const hasContent = inputBox.value.value.trim().length > 0
  hasText.value = hasContent
  if (rightIcons.value) rightIcons.value.style.display = hasContent ? 'none' : 'flex'
  if (sendBtn.value) sendBtn.value.style.display = hasContent ? 'flex' : 'none'
}

/**
 * 处理输入变化
 */
const handleInput = () => {
  autoResizeTextarea()
  updateButtonVisibility()
}

/**
 * 自动调整文本框高度
 */
const autoResizeTextarea = () => {
  const textarea = inputBox.value
  textarea.style.height = 'auto'
  const maxHeight = 24 * 6
  textarea.style.height = Math.min(textarea.scrollHeight, maxHeight) + 'px'
  textarea.style.overflowY = textarea.scrollHeight > maxHeight ? 'auto' : 'hidden'
}

/**
 * 处理按键事件（Enter 发送，Shift+Enter 换行）
 * @param {KeyboardEvent} e
 */
const handleKeypress = (e) => {
  if (e.key === 'Enter' && !e.shiftKey && !e.ctrlKey && !e.metaKey) {
    e.preventDefault()
    sendMessage()
  }
}

// ============================================================
// 语音识别
// ============================================================

/**
 * 初始化语音识别
 * @returns {SpeechRecognition|null}
 */
const initSpeechRecognition = () => {
  const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition
  if (!SpeechRecognition) return null

  const recognition = new SpeechRecognition()
  recognition.lang = 'zh-CN'
  recognition.continuous = true
  recognition.interimResults = true

  recognition.onresult = (e) => {
    let interimText = ''
    for (let i = e.resultIndex; i < e.results.length; i++) {
      const transcript = e.results[i][0].transcript
      if (e.results[i].isFinal) {
        finalText += transcript + ' '
      } else {
        interimText = transcript
      }
    }
    inputBox.value.value = (finalText + interimText).trim()
    hasText.value = inputBox.value.value.trim().length > 0
    autoResizeTextarea()
  }

  recognition.onend = () => {
    if (isRecordingActive) {
      try { recognition.start() } catch (err) {
        console.error('语音识别重启失败:', err)
      }
    }
  }

  recognition.onerror = (err) => {
    console.error('语音识别错误:', err)
    stopRecording()
  }

  return recognition
}

/**
 * 切换录音状态
 */
const toggleVoiceRecording = () => {
  isRecording.value ? stopRecording() : startRecording()
}

/**
 * 开始录音
 */
const startRecording = () => {
  if (!speechRecognition) speechRecognition = initSpeechRecognition()
  if (!speechRecognition) {
    alert('你的浏览器不支持语音转文字，请使用 Chrome / Edge 浏览器')
    return
  }

  finalText = inputBox.value.value.trim() ? inputBox.value.value.trim() + ' ' : ''
  isRecordingActive = true
  isRecording.value = true
  hasText.value = false

  try { speechRecognition.start() } catch (err) {
    console.error('语音识别启动失败:', err)
    isRecording.value = false
    isRecordingActive = false
  }
}

/**
 * 停止录音
 */
const stopRecording = () => {
  isRecordingActive = false
  isRecording.value = false
  if (speechRecognition) {
    try { speechRecognition.stop() } catch (err) {
      console.error('语音识别停止失败:', err)
    }
  }
  updateButtonVisibility()
  if (inputBox.value.value.trim()) autoResizeTextarea()
}

// ============================================================
// 核心聊天功能
// ============================================================

/**
 * 清空输入框
 */
const clearInput = () => {
  inputBox.value.value = ''
  inputBox.value.style.height = 'auto'
  inputBox.value.style.overflowY = 'hidden'
  hasText.value = false
  finalText = ''
  updateButtonVisibility()
}

/**
 * 确保会话存在（若尚未创建则创建）
 * @param {string} text - 首条消息文本
 */
const ensureThreadExists = async (text) => {
  if (currentThreadId.value) return
  const usedId = tempThreadId.value
  await chatApi.createThread(text.substring(0, 20), usedId)
  isTempIdUsed.value = true
  tempThreadId.value = await chatApi.getNewThreadId()
  currentThreadId.value = usedId
  await loadThreads()
}

/**
 * 发送消息（核心：响应式更新 messageList，使用 WebWorker 处理数据）
 */
const sendMessage = async () => {
  stopRecording()
  const text = inputBox.value.value.trim()
  if (!text) return

  await ensureThreadExists(text)
  hasMessages.value = true
  clearInput()

  // 初始化 WebWorker（首次使用时）
  initStreamWorker()
  resetStreamWorker()

  // 添加用户消息到列表
  messageList.value.push({
    id: generateMsgId(),
    type: 'user',
    textContent: text
  })

  // 创建空的助手消息对象用于流式更新
  const assistantMsg = createEmptyAssistantMsg()
  messageList.value.push(assistantMsg)
  
  // 设置当前助手消息引用（Worker 回调使用）
  currentAssistantMsg.value = assistantMsg

  // 等待 DOM 更新后滚动到底部
  await nextTick()
  scrollToBottom()

  try {
    const result = chatApi.streamChat(text, currentThreadId.value, {
      thinking: thinkingEnabled.value,
      baiduBaike: baiduBaikeEnabled.value,
      expertMode: expertMode.value
    })
    for await (const data of result.stream()) {
      // 将原始数据发送给 WebWorker 处理
      streamWorker.postMessage({
        type: 'PROCESS_STREAM',
        data: JSON.stringify(data)
      })
    }
    // 通知 Worker 流结束
    streamWorker.postMessage({
      type: 'STREAM_END'
    })
  } catch (error) {
    console.error('Chat error:', error)
    assistantMsg.textContent = '抱歉，发生了错误，请稍后重试。'
    assistantMsg.status = 'finished'
  }
}

/**
 * 滚动到底部
 */
const scrollToBottom = () => {
  if (chatContainerRef.value) {
    chatContainerRef.value.scrollTop = chatContainerRef.value.scrollHeight
  }
}

/**
 * 加载会话列表
 */
const loadThreads = async () => {
  threads.value = await chatApi.getThreads()
}

/**
 * 选择会话并加载历史记录（核心：重构 messageList）
 * @param {string} threadId - 会话 ID
 */
const selectThread = async (threadId) => {
  currentThreadId.value = threadId
  hasMessages.value = false
  loadingHistory.value = true
  clearMarkdownCache()

  // 清空现有消息列表
  messageList.value = []

  try {
    const history = await chatApi.getChatHistory(threadId)
    loadingHistory.value = false

    if (history && history.messages && history.messages.length > 0) {
      // 将历史消息转换为 messageList 格式
      history.messages.forEach(msg => {
        const mt = msg.messageType

        // USER 类型
        if (mt === 'USER') {
          messageList.value.push({
            id: generateMsgId(),
            type: 'user',
            textContent: msg.textContent || ''
          })
          return
        }

        // ASSISTANT / TOOL 类型 → 统一转换为 assistant 消息
        if (mt === 'ASSISTANT' || mt === 'TOOL') {
          const assistantMsg = createEmptyAssistantMsg(msg.agentName || '')

          // 填充文本内容
          if (msg.textContent) {
            assistantMsg.textContent = msg.textContent
          }

          // 填充思考内容
          if (msg.reasoningContent) {
            assistantMsg.reasoningContent = msg.reasoningContent
            assistantMsg.thinkingFinished = true
            assistantMsg.collapsedKeys.set('thinking', true)
          }

          // 填充工具调用
          if (msg.toolCalls && msg.toolCalls.length > 0) {
            msg.toolCalls.forEach((tc, idx) => {
              assistantMsg.toolCalls.push(tc)
              assistantMsg.collapsedKeys.set(`tool-${idx}`, true)
            })
          }

          // 填充工具结果
          if (msg.toolResults && msg.toolResults.length > 0) {
            msg.toolResults.forEach((tr, idx) => {
              assistantMsg.toolResults.push(tr)
              assistantMsg.collapsedKeys.set(`result-${idx}`, true)
            })
          }

          assistantMsg.status = 'finished'
          messageList.value.push(assistantMsg)
        }
      })

      hasMessages.value = true
      await nextTick()
      scrollToBottom()
    }
  } catch (error) {
    console.error('Failed to load chat history:', error)
    loadingHistory.value = false
  }
}

// ============================================================
// 新建对话
// ============================================================

/**
 * 创建新对话
 */
const createNewChat = async () => {
  if (currentThreadId.value) {
    const currentThread = threads.value.find(t => t.id === currentThreadId.value)
    if (currentThread && currentThread.name === '新对话' && !hasMessages.value) {
      return
    }
    if (!isTempIdUsed.value) {
      currentThreadId.value = null
    } else {
      tempThreadId.value = await chatApi.getNewThreadId()
      isTempIdUsed.value = false
      currentThreadId.value = null
    }
  }
  hasMessages.value = false
  messageList.value = []
  resetStreamWorker()
}

// ============================================================
// 会话管理操作
// ============================================================

/**
 * 置顶/取消置顶会话
 * @param {Object} thread
 */
const handlePin = async (thread) => {
  if (!thread) return
  await chatApi.togglePin(thread.id)
  await loadThreads()
}

/**
 * 分享会话
 * @param {Object} thread
 */
const handleShare = (thread) => {
  if (!thread) return
  alert('分享功能开发中...')
}

/**
 * 重命名会话
 * @param {Object} thread
 */
const handleRename = async (thread) => {
  if (!thread) return
  try {
    const { value } = await ElMessageBox.prompt('请输入新的会话名称', '编辑对话名称', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputValue: thread.name,
      inputPattern: /\S/,
      inputErrorMessage: '会话名称不能为空',
      lockScroll: true,
      draggable: false,
      closeOnClickModal: true,
      closeOnPressEscape: true
    })
    if (value?.trim()) {
      await chatApi.updateThreadName(thread.id, value.trim())
      await loadThreads()
    }
  } catch {}
}

/**
 * 举报会话
 * @param {Object} thread
 */
const handleReport = (thread) => {
  if (!thread) return
  alert('举报功能开发中...')
}

/**
 * 删除会话
 * @param {Object} thread
 */
const handleDelete = async (thread) => {
  if (!thread) return
  try {
    await ElMessageBox.confirm('确定要删除这个会话吗？', '删除会话', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await chatApi.deleteThread(thread.id)
    if (currentThreadId.value === thread.id) {
      currentThreadId.value = null
      hasMessages.value = false
      messageList.value = []
      if (isTempIdUsed.value) {
        tempThreadId.value = await chatApi.getNewThreadId()
        isTempIdUsed.value = false
      }
    }
    await loadThreads()
  } catch {}
}

/**
 * 处理历史会话项点击
 * @param {Event} e
 * @param {Object} thread
 */
const handleHistoryItemClick = (e, thread) => {
  if (e.target.closest('.more-btn')) return
  if (currentThreadId.value === thread.id) return
  selectThread(thread.id)
}

// ============================================================
// 生命周期
// ============================================================

onMounted(async () => {
  await loadThreads()
  tempThreadId.value = await chatApi.getNewThreadId()
  isTempIdUsed.value = false
})

onUnmounted(() => {
  destroyStreamWorker()
})
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
}

.chat-view {
  background-color: #fff;
  color: #333;
  display: flex;
  height: 100vh;
  overflow: hidden;
}

.sidebar {
  width: 0;
  background: #ffffff;
  border-right: 1px solid #e5e6eb;
  transition: width 0.3s ease;
  overflow: hidden;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
}

.sidebar.show {
  width: 320px;
}

.sidebar-content {
  width: 320px;
  height: 100%;
  display: flex;
  flex-direction: column;
  padding: 20px 16px;
}

.product-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 24px;
}

.product-header .avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: #f3f4f6;
  overflow: hidden;
}

.product-header .avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-header .name {
  font-size: 24px;
  font-weight: 600;
  color: #111827;
}

.new-chat-btn {
  width: 100%;
  padding: 12px 16px;
  background: #eff6ff;
  color: #2563eb;
  border: none;
  border-radius: 12px;
  font-size: 18px;
  font-weight: 500;
  display: flex;
  align-items: center;
  justify-content: space-between;
  cursor: pointer;
  transition: background 0.2s;
  margin-bottom: 24px;
}

.new-chat-btn:hover {
  background: #dbeafe;
}

.new-chat-btn .shortcut {
  font-size: 14px;
  color: #94a3b8;
}

.history-section {
  flex: 1;
  overflow-y: auto;
  position: relative;
}

.history-title {
  font-size: 16px;
  color: #94a3b8;
  margin-bottom: 12px;
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.history-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.2s;
  position: relative;
}

.history-item:hover {
  background: #f3f4f6;
}

.history-item.active {
  background: #eff6ff;
}

.history-item .icon {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: #f3f4f6;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #94a3b8;
  font-size: 14px;
  flex-shrink: 0;
}

.history-item .icon .pinned-icon {
  color: #2563eb;
}

.history-item .title {
  flex: 1;
  font-size: 18px;
  color: #111827;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  padding: 2px 4px;
  border-radius: 4px;
}

.history-item .more-btn {
  width: 24px;
  height: 24px;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #94a3b8;
  opacity: 0;
  transition: opacity 0.2s;
  flex-shrink: 0;
  cursor: pointer;
}

.history-item:hover .more-btn {
  opacity: 1;
}

.history-item .more-btn:hover {
  background: #e5e7eb;
}

.thread-action-popover {
  background: #ffffff;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  padding: 8px 0;
  min-width: 160px;
}

.action-menu-list {
  display: flex;
  flex-direction: column;
}

.action-menu-item {
  padding: 10px 16px;
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  transition: background 0.2s;
  font-size: 14px;
  color: #111827;
  white-space: nowrap;
}

.action-menu-item:hover {
  background: #f3f4f6;
}

.action-menu-item.delete {
  color: #ef4444;
}

.user-footer {
  margin-top: auto;
  padding-top: 16px;
  border-top: 1px solid #e5e6eb;
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
}

.user-footer .avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #f3f4f6;
  overflow: hidden;
}

.user-footer .avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-footer .name {
  flex: 1;
  font-size: 20px;
  font-weight: 500;
  color: #111827;
}

.user-footer .arrow {
  color: #94a3b8;
}

.main-wrapper {
  flex: 1;
  display: flex;
  flex-direction: column;
  height: 100vh;
}

.top-nav {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 20px;
  background: rgba(255, 255, 255, 0.72);
  backdrop-filter: saturate(180%) blur(20px);
  -webkit-backdrop-filter: saturate(180%) blur(20px);
  border-bottom: 1px solid rgba(0, 0, 0, 0.04);
  position: relative;
  z-index: 100;
}

.nav-left {
  display: flex;
  gap: 8px;
}

.menu-btn {
  font-size: 18px;
  background: none;
  border: none;
  cursor: pointer;
  color: #1d1d1f;
  padding: 8px;
  border-radius: 8px;
  transition: all 0.2s ease;
}

.menu-btn:hover {
  background: rgba(0, 0, 0, 0.04);
}

.nav-title {
  font-size: 15px;
  font-weight: 500;
  color: #1d1d1f;
}

.top-right-btn {
  background: none;
  border: none;
  font-size: 16px;
  cursor: pointer;
  color: #1d1d1f;
  padding: 8px;
  border-radius: 8px;
  transition: all 0.2s ease;
}

.top-right-btn:hover {
  background: rgba(0, 0, 0, 0.04);
}

/* ============================================================ */
/* 聊天消息容器 - 由 v-for messageList 渲染                      */
/* ============================================================ */
.chat-container {
  flex: 1;
  overflow-y: auto;
  padding: 20px 16px;
  display: none;
  will-change: transform;
  transform: translateZ(0);
}

.chat-container.show {
  display: block;
}

/* 消息通用样式 */
.message-wrapper {
  max-width: 55%;
  line-height: 1.5;
  word-wrap: break-word;
  overflow-wrap: break-word;
}

.message-user {
  margin-left: auto !important;
  margin-top: 16px;
  margin-bottom: 16px;
}

.message-user .message-bubble {
  margin-left: auto;
  background: #2d8cf0;
  color: #fff;
  padding: 10px 14px;
  border-radius: 14px 14px 4px 14px;
  display: inline-block;
}

.message-bot {
  margin-right: auto !important;
}

/* AI 消息容器 */
.ai-message-wrapper {
  max-width: 85%;
  background: #f5f5f5;
  padding: 16px;
  border-radius: 14px 14px 14px 4px;
  will-change: transform;
  transform: translateZ(0);
}

.agent-label {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 3px 10px;
  border-radius: 10px;
  background: linear-gradient(135deg, #e0edff, #d4e4ff);
  color: #2563eb;
  font-size: 11px;
  font-weight: 600;
  margin-bottom: 10px;
  letter-spacing: 0.3px;
}

.agent-label i {
  font-size: 10px;
}

/* 连续 AI 消息的圆角处理 */
.message-bot + .message-bot .ai-message-wrapper {
  border-top-left-radius: 0;
  border-top-right-radius: 0;
  margin-top: -2px;
  padding-top: 14px;
  border-bottom-left-radius: 14px;
  border-bottom-right-radius: 4px;
}

.message-bot .ai-message-wrapper {
  border-bottom-left-radius: 14px;
  border-bottom-right-radius: 4px;
}

/* 折叠面板通用样式 */
.collapsible-panel {
  margin-bottom: 8px;
}

.collapsible-header {
  display: flex;
  align-items: center;
  color: #888;
  font-size: 14px;
  cursor: pointer;
  user-select: none;
  padding: 6px 0;
  transition: color 0.2s;
  gap: 6px;
}

.collapsible-header:hover {
  color: #555;
}

.collapsible-header .arrow-icon {
  margin-left: auto;
  transition: transform 0.2s ease;
  font-size: 12px;
}

.collapsible-header .arrow-icon.rotated {
  transform: rotate(180deg);
}

.collapsible-content {
  font-size: 13px;
  line-height: 1.6;
  color: #888;
  padding: 8px 0 8px 20px;
  word-break: break-word;
  overflow-wrap: break-word;
  max-height: 200px;
  overflow-y: auto;
}

.collapsible-content pre {
  background: #eee;
  padding: 8px;
  border-radius: 6px;
  overflow-x: auto;
  font-size: 12px;
  margin: 4px 0;
  white-space: pre-wrap;
  word-break: break-all;
}

/* 加载动画 */
.loading-dots {
  display: flex;
  gap: 4px;
  padding: 4px 0;
}

.loading-dots span {
  width: 6px;
  height: 6px;
  background: #888;
  border-radius: 50%;
  animation: dot-bounce 1.4s infinite ease-in-out both;
}

.loading-dots span:nth-child(1) { animation-delay: -0.32s; }
.loading-dots span:nth-child(2) { animation-delay: -0.16s; }

@keyframes dot-bounce {
  0%, 80%, 100% { transform: scale(0); }
  40% { transform: scale(1); }
}

/* ============================================================ */
/* 输入区域样式                                                    */
/* ============================================================ */
.input-area {
  padding: 12px 20px 20px;
  background: transparent;
}

.input-card {
  background: #ffffff;
  border-radius: 16px;
  border: 1px solid rgba(0, 0, 0, 0.06);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  transition: all 0.2s ease;
  overflow: hidden;
}

.input-card.focused {
  border-color: rgba(0, 102, 204, 0.4);
  box-shadow: 0 4px 20px rgba(0, 102, 204, 0.12);
}

.input-top {
  padding: 12px 14px 4px;
}

.message-input {
  width: 100%;
  border: none;
  background: transparent;
  outline: none;
  font-size: 14px;
  line-height: 24px;
  color: #333;
  resize: none;
  overflow: hidden;
  min-height: 24px;
  max-height: calc(24px * 6);
  padding: 0;
  font-family: inherit;
}

.message-input::placeholder {
  color: #999;
}

.input-bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 6px 8px 8px;
  gap: 8px;
}

.toolbar-left {
  display: flex;
  align-items: center;
  gap: 4px;
  flex: 1;
  min-width: 0;
  overflow-x: auto;
}

.toolbar-left::-webkit-scrollbar {
  display: none;
}

.toolbar-right {
  display: flex;
  align-items: center;
  gap: 4px;
  flex-shrink: 0;
}

.switch-btns {
  display: flex;
  align-items: center;
  gap: 4px;
}

.toolbar-btn {
  background: none;
  border: none;
  font-size: 14px;
  color: #86868b;
  cursor: pointer;
  width: 32px;
  height: 32px;
  flex-shrink: 0;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.toolbar-btn:hover {
  color: #1d1d1f;
  background: rgba(0, 0, 0, 0.04);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
}

.toolbar-btn.tag-btn {
  width: auto;
  padding: 0 10px;
  border-radius: 16px;
  font-size: 12px;
  gap: 4px;
  white-space: nowrap;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.06);
}

.toolbar-btn.tag-btn:hover {
  box-shadow: 0 3px 10px rgba(0, 0, 0, 0.1);
}

.toolbar-btn.tag-btn.active {
  color: #fff;
  background-color: #0066cc;
  box-shadow: 0 2px 8px rgba(0, 102, 204, 0.3);
}

.toolbar-btn.tag-btn.active:hover {
  background-color: #0077ed;
  box-shadow: 0 4px 16px rgba(0, 102, 204, 0.4);
}

.toolbar-btn.tag-btn i,
.toolbar-btn.tag-btn span {
  font-size: 12px;
  font-weight: 500;
}

.send-btn {
  color: #fff !important;
  background-color: #0066cc;
  box-shadow: 0 2px 8px rgba(0, 102, 204, 0.3);
}

.send-btn:hover {
  color: #fff !important;
  background: #0077ed;
  box-shadow: 0 4px 16px rgba(0, 102, 204, 0.4);
}

.send-btn i {
  font-size: 14px;
}

.recording-btn {
  color: #fff !important;
  background-color: #ff4444;
  box-shadow: 0 2px 8px rgba(255, 68, 68, 0.4);
  animation: recording-pulse 1.5s ease-in-out infinite;
}

.recording-btn:hover {
  background: #cc0000;
  box-shadow: 0 4px 16px rgba(255, 68, 68, 0.5);
}

@keyframes recording-pulse {
  0%, 100% { box-shadow: 0 2px 8px rgba(255, 68, 68, 0.4); }
  50% { box-shadow: 0 2px 16px rgba(255, 68, 68, 0.7); }
}

/* ============================================================ */
/* 响应式样式                                                      */
/* ============================================================ */
@media (max-width: 768px) {
  .input-area {
    padding: 8px 12px 12px;
  }
  .input-card {
    border-radius: 12px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  }
  .input-top {
    padding: 10px 12px 2px;
  }
  .message-input {
    font-size: 15px;
    line-height: 24px;
  }
  .input-bottom {
    padding: 4px 6px 6px;
    gap: 6px;
  }
  .toolbar-left { gap: 2px; }
  .toolbar-right { gap: 2px; }
  .switch-btns { gap: 2px; }
  .toolbar-btn {
    width: 30px;
    height: 30px;
    font-size: 13px;
  }
  .toolbar-btn.tag-btn {
    padding: 0 8px;
    border-radius: 14px;
  }
  .send-btn {
    width: 30px;
    height: 30px;
  }
  .send-btn i {
    font-size: 13px;
  }
}

.history-section::-webkit-scrollbar {
  width: 6px;
}

.history-section::-webkit-scrollbar-thumb {
  background: #d1d5db;
  border-radius: 3px;
}

/* ============================================================ */
/* 骨架屏样式                                                      */
/* ============================================================ */
.skeleton-wrapper {
  padding: 20px 16px;
}

.skeleton-message {
  height: 60px;
  border-radius: 12px;
  margin-bottom: 16px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
}

.skeleton-user {
  margin-left: auto;
  width: 60%;
  background: linear-gradient(90deg, #d0e4ff 25%, #b8d4f8 50%, #d0e4ff 75%);
  background-size: 200% 100%;
}

.skeleton-bot {
  margin-right: auto;
  margin-left: 0;
  width: 60%;
}

@keyframes skeleton-loading {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

/* ============================================================ */
/* 欢迎页样式                                                      */
/* ============================================================ */
.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.main-content.hide {
  display: none;
}

.empty-icon {
  width: 64px;
  height: 64px;
  margin-bottom: 20px;
  color: #2d8cf0;
}

.welcome-title {
  font-size: 18px;
  font-weight: 500;
  margin-bottom: 10px;
}

.welcome-desc {
  font-size: 14px;
  color: #666;
  text-align: center;
  line-height: 1.6;
  white-space: nowrap;
}

.content-area {
  flex: 1;
  display: flex;
  height: 100vh;
  overflow: hidden;
}

.content-area.with-map .main-wrapper {
  width: 50%;
  transition: width 0.3s ease;
}

.main-wrapper {
  flex: 1;
  display: flex;
  flex-direction: column;
  height: 100vh;
  transition: width 0.3s ease;
}

.map-panel {
  width: 50%;
  height: 100vh;
  border-left: 1px solid #e5e6eb;
  background: #fff;
}

.map-toggle-btn {
  position: fixed;
  bottom: 100px;
  right: 24px;
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: #fff;
  border: 1px solid #e5e6eb;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  z-index: 1000;
  transition: all 0.2s ease;
  color: #666;
  font-size: 18px;
}

.map-toggle-btn:hover {
  background: #f5f5f5;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
  color: #333;
}
</style>
