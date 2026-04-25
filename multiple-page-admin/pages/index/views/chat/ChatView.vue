<template>
  <div class="chat-view">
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

    <div class="main-wrapper">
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

      <div class="chat-container" ref="chatContainer"></div>

      <div class="main-content" ref="emptyState">
        <svg class="empty-icon" viewBox="0 0 24 24" fill="currentColor">
          <path d="M12 2L13.5 8.5L20 10L13.5 11.5L12 18L10.5 11.5L4 10L10.5 8.5L12 2Z"></path>
          <path d="M18 4L18.5 6L20 6.5L18.5 7L18 9L17.5 7L16 6.5L17.5 6L18 4Z"></path>
          <path d="M18 14L18.5 16L20 16.5L18.5 17L18 19L17.5 17L16 16.5L17.5 16L18 14Z"></path>
        </svg>
        <div class="welcome-title">欢迎回来!</div>
        <div class="welcome-desc">你可以继续之前的对话，也可以开始新的对话。</div>
      </div>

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
                <i class="fa-solid fa-book"></i><span>百度百科</span>
              </button>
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
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { useChatSidebarStore } from '../../stores/chatSidebar'
import { chatApi } from '../../api/chat'
import { ElMessageBox } from 'element-plus'

const router = useRouter()
const sidebarStore = useChatSidebarStore()

const chatContainer = ref(null)
const emptyState = ref(null)
const inputBox = ref(null)
const rightIcons = ref(null)
const sendBtn = ref(null)
const isInputFocused = ref(false)
const isRecording = ref(false)
const hasText = ref(false)

let speechRecognition = null
let isRecordingActive = false
let finalText = ''

const currentThreadId = ref(null)
const threads = ref([])
const hasMessages = ref(false)
const tempThreadId = ref(null)
const isTempIdUsed = ref(false)
const thinkingEnabled = ref(false)
const baiduBaikeEnabled = ref(false)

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

const currentThreadName = computed(() => {
  const thread = threads.value.find(t => t.id === currentThreadId.value)
  return thread ? thread.name : '新对话'
})

// 切换侧边栏
const toggleSidebar = () => {
  sidebarStore.toggle()
}

// 返回上一页
const goBack = () => {
  if (window.history.length > 1) {
    router.back()
  } else {
    router.push('/')
  }
}

// 更新底部按钮显示状态
const updateButtonVisibility = () => {
  const hasContent = inputBox.value.value.trim().length > 0
  hasText.value = hasContent
  if (rightIcons.value) rightIcons.value.style.display = hasContent ? 'none' : 'flex'
  if (sendBtn.value) sendBtn.value.style.display = hasContent ? 'flex' : 'none'
}

// 处理输入变化
const handleInput = () => {
  autoResizeTextarea()
  updateButtonVisibility()
}

// 初始化语音识别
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

// 切换录音状态
const toggleVoiceRecording = () => {
  isRecording.value ? stopRecording() : startRecording()
}

// 开始录音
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

// 停止录音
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

// 自动调整文本框高度
const autoResizeTextarea = () => {
  const textarea = inputBox.value
  textarea.style.height = 'auto'
  const maxHeight = 24 * 6
  textarea.style.height = Math.min(textarea.scrollHeight, maxHeight) + 'px'
  textarea.style.overflowY = textarea.scrollHeight > maxHeight ? 'auto' : 'hidden'
}

// 处理按键事件
const handleKeypress = (e) => {
  if (e.key === 'Enter' && !e.shiftKey && !e.ctrlKey && !e.metaKey) {
    e.preventDefault()
    sendMessage()
  }
}

// 发送消息
const sendMessage = async () => {
  stopRecording()
  const text = inputBox.value.value.trim()
  if (!text) return

  await ensureThreadExists(text)
  showChatInterface()
  appendMsg(text, 'user')
  clearInput()

  const botMsg = appendMsg('', 'bot')
  try {
    const result = chatApi.streamChat(text, currentThreadId.value, { thinking: thinkingEnabled.value, baiduBaike: baiduBaikeEnabled.value })
    for await (const chunk of result.stream()) {
      botMsg.textContent += chunk
      chatContainer.value.scrollTop = chatContainer.value.scrollHeight
    }
  } catch (error) {
    console.error('Chat error:', error)
    botMsg.textContent = '抱歉，发生了错误，请稍后重试。'
  }
}

// 确保会话存在
const ensureThreadExists = async (text) => {
  if (currentThreadId.value) return
  const usedId = tempThreadId.value
  await chatApi.createThread(text.substring(0, 20), usedId)
  isTempIdUsed.value = true
  tempThreadId.value = await chatApi.getNewThreadId()
  currentThreadId.value = usedId
  await loadThreads()
}

// 显示聊天界面
const showChatInterface = () => {
  emptyState.value.classList.add('hide')
  chatContainer.value.classList.add('show')
  hasMessages.value = true
}

// 清空输入框
const clearInput = () => {
  inputBox.value.value = ''
  inputBox.value.style.height = 'auto'
  inputBox.value.style.overflowY = 'hidden'
  hasText.value = false
  finalText = ''
  updateButtonVisibility()
}

// 添加消息到聊天区域
const appendMsg = (content, role) => {
  const div = document.createElement('div')
  div.className = `message message-${role}`
  div.textContent = content
  chatContainer.value.appendChild(div)
  chatContainer.value.scrollTop = chatContainer.value.scrollHeight
  return div
}

// 加载会话列表
const loadThreads = async () => {
  threads.value = await chatApi.getThreads()
}

// 选择会话
const selectThread = async (threadId) => {
  currentThreadId.value = threadId
  hasMessages.value = false

  chatContainer.value.innerHTML = ''
  chatContainer.value.classList.add('show')
  emptyState.value.classList.add('hide')
  showSkeleton()

  try {
    const history = await chatApi.getChatHistory(threadId)
    hideSkeleton()
    if (history && history.messages && history.messages.length > 0) {
      history.messages.forEach(msg => {
        const role = msg.type?.toLowerCase() === 'user' ? 'user' : 'bot'
        appendMsg(msg.content || '', role)
      })
      hasMessages.value = true
    } else {
      emptyState.value.classList.remove('hide')
      chatContainer.value.classList.remove('show')
    }
  } catch (error) {
    console.error('Failed to load chat history:', error)
    hideSkeleton()
    emptyState.value.classList.remove('hide')
    chatContainer.value.classList.remove('show')
  }
}

// 显示骨架屏
const showSkeleton = () => {
  chatContainer.value.innerHTML = `
    <div class="skeleton-wrapper">
      <div class="skeleton-message skeleton-bot"></div>
      <div class="skeleton-message skeleton-user"></div>
      <div class="skeleton-message skeleton-bot"></div>
      <div class="skeleton-message skeleton-user"></div>
    </div>
  `
}

// 隐藏骨架屏
const hideSkeleton = () => {
  const skeleton = chatContainer.value.querySelector('.skeleton-wrapper')
  if (skeleton) skeleton.remove()
}

// 创建新对话
const createNewChat = async () => {
  if (currentThreadId.value) {
    const currentThread = threads.value.find(t => t.id === currentThreadId.value)
    if (currentThread && currentThread.name === '新对话' && !hasMessages.value) {
      emptyState.value.classList.remove('hide')
      chatContainer.value.classList.remove('show')
      chatContainer.value.innerHTML = ''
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
  emptyState.value.classList.remove('hide')
  chatContainer.value.classList.remove('show')
  chatContainer.value.innerHTML = ''
}

// 置顶会话
const handlePin = async (thread) => {
  if (!thread) return
  await chatApi.togglePin(thread.id)
  await loadThreads()
}

// 分享会话
const handleShare = (thread) => {
  if (!thread) return
  alert('分享功能开发中...')
}

// 重命名会话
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

// 举报会话
const handleReport = (thread) => {
  if (!thread) return
  alert('举报功能开发中...')
}

// 删除会话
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
      emptyState.value.classList.remove('hide')
      chatContainer.value.classList.remove('show')
      chatContainer.value.innerHTML = ''
      if (isTempIdUsed.value) {
        tempThreadId.value = await chatApi.getNewThreadId()
        isTempIdUsed.value = false
      }
    }
    await loadThreads()
  } catch {}
}

// 处理历史项点击
const handleHistoryItemClick = (e, thread) => {
  if (e.target.closest('.more-btn')) return
  if (currentThreadId.value === thread.id) return
  selectThread(thread.id)
}

onMounted(async () => {
  await loadThreads()
  tempThreadId.value = await chatApi.getNewThreadId()
  isTempIdUsed.value = false
})

onUnmounted(() => {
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

.chat-container {
  flex: 1;
  overflow-y: auto;
  padding: 20px 16px;
  display: none;
}

.chat-container.show {
  display: block;
}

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

.message {
  margin-bottom: 16px;
  max-width: 55%;
  line-height: 1.5;
  word-wrap: break-word;
  overflow-wrap: break-word;
}

.message-user {
  margin-left: auto !important;
  background: #2d8cf0;
  color: #fff;
  padding: 10px 14px;
  border-radius: 14px 14px 4px 14px;
}

.message-bot {
  margin-right: auto !important;
  background: #f5f5f5;
  color: #333;
  padding: 10px 14px;
  border-radius: 14px 14px 14px 4px;
}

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

.toolbar-btn.tag-btn i {
  font-size: 12px;
}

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
  0%, 100% {
    box-shadow: 0 2px 8px rgba(255, 68, 68, 0.4);
  }
  50% {
    box-shadow: 0 2px 16px rgba(255, 68, 68, 0.7);
  }
}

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

  .toolbar-left {
    gap: 2px;
  }

  .toolbar-right {
    gap: 2px;
  }

  .switch-btns {
    gap: 2px;
  }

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

/* 骨架屏样式 */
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
  margin-right: 0;
  width: 60%;
  background: linear-gradient(90deg, #d0e4ff 25%, #b8d4f8 50%, #d0e4ff 75%);
  background-size: 200% 100%;
}

.skeleton-bot {
  margin-right: auto;
  margin-left: 0;
  width: 60%;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
}

@keyframes skeleton-loading {
  0% {
    background-position: 200% 0;
  }
  100% {
    background-position: -200% 0;
  }
}
</style>