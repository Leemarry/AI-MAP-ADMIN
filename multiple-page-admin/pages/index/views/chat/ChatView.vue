<template>
  <div class="chat-view">
    <div class="sidebar" :class="{ show: sidebarOpen }"></div>

    <div class="main-wrapper">
      <div class="top-nav">
        <div class="nav-left">
          <button class="menu-btn" @click="toggleSidebar">
            <i class="fa-solid fa-bars"></i>
          </button>
          <button class="menu-btn">
            <i class="fa-solid fa-plus"></i>
          </button>
        </div>
        <div class="nav-title">新对话</div>
        <button class="top-right-btn" @click="goBack">
          <i class="fa-solid fa-arrow-left"></i>
        </button>
      </div>

      <div class="chat-container" ref="chatContainer"></div>

      <div class="main-content" ref="emptyState">
        <svg class="empty-icon" viewBox="0 0 24 24" fill="currentColor">
          <path d="M12 2L13.5 8.5L20 10L13.5 11.5L12 18L10.5 11.5L4 10L10.5 8.5L12 2Z" />
          <path d="M18 4L18.5 6L20 6.5L18.5 7L18 9L17.5 7L16 6.5L17.5 6L18 4Z" />
          <path d="M18 14L18.5 16L20 16.5L18.5 17L18 19L17.5 17L16 16.5L17.5 16L18 14Z" />
        </svg>
        <div class="welcome-title">欢迎回来!</div>
        <div class="welcome-desc">你可以继续之前的对话，也可以开始新的对话。</div>
      </div>

      <div class="input-area">
        <div class="function-tags">
          <button class="tag-btn">
            <i class="fa-solid fa-brain"></i>深度思考
          </button>
          <button class="tag-btn">
            <i class="fa-solid fa-magnifying-glass"></i>实时搜索
          </button>
        </div>
        <div class="input-wrapper">
          <button class="icon-btn" title="相机">
            <i class="fa-solid fa-camera"></i>
          </button>

          <input
            type="text"
            class="message-input"
            ref="inputBox"
            placeholder="给 Chatmoe 发送消息"
            @input="handleInput"
            @keypress="handleKeypress"
          >

          <div class="right-icons" ref="rightIcons">
            <button class="icon-btn" title="语音">
              <i class="fa-solid fa-microphone"></i>
            </button>
            <button class="icon-btn" title="更多">
              <i class="fa-solid fa-plus"></i>
            </button>
          </div>

          <button class="icon-btn send-icon" ref="sendBtn" style="display:none;" @click="sendMessage">
            <i class="fa-solid fa-paper-plane"></i>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { chatApi } from '../../api/chat'

const router = useRouter()
const chatContainer = ref(null)
const emptyState = ref(null)
const inputBox = ref(null)
const rightIcons = ref(null)
const sendBtn = ref(null)
const sidebarOpen = ref(false)
const threadId = ref(null)

const toggleSidebar = () => {
  sidebarOpen.value = !sidebarOpen.value
}

const goBack = () => {
  if (window.history.length > 1) {
    router.back()
  } else {
    router.push('/')
  }
}

const handleInput = () => {
  if (inputBox.value.value.trim()) {
    rightIcons.value.style.display = 'none'
    sendBtn.value.style.display = 'flex'
  } else {
    rightIcons.value.style.display = 'flex'
    sendBtn.value.style.display = 'none'
  }
}

const handleKeypress = (e) => {
  if (e.key === 'Enter') {
    sendMessage()
  }
}

const sendMessage = async () => {
  const text = inputBox.value.value.trim()
  if (!text) return

  if (!threadId.value) {
    threadId.value = crypto.randomUUID()
  }

  emptyState.value.classList.add('hide')
  chatContainer.value.classList.add('show')

  appendMsg(text, 'user')
  inputBox.value.value = ''
  rightIcons.value.style.display = 'flex'
  sendBtn.value.style.display = 'none'

  const botMsg = appendMsg('', 'bot')
  try {
    const result = chatApi.streamChat(text, threadId.value)
    for await (const chunk of result.stream()) {
      botMsg.textContent += chunk
      chatContainer.value.scrollTop = chatContainer.value.scrollHeight
    }
  } catch (error) {
    console.error('Chat error:', error)
    botMsg.textContent = '抱歉，发生了错误，请稍后重试。'
  }
}

const appendMsg = (content, role) => {
  const div = document.createElement('div')
  div.className = `message message-${role}`
  div.textContent = content
  chatContainer.value.appendChild(div)
  chatContainer.value.scrollTop = chatContainer.value.scrollHeight
  return div
}

const typeWriter = (el, text) => {
  let i = 0
  const write = () => {
    if (i < text.length) {
      el.textContent += text[i++]
      chatContainer.value.scrollTop = chatContainer.value.scrollHeight
      setTimeout(write, 20)
    }
  }
  write()
}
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
  background: #f7f8fa;
  border-right: 1px solid #e5e6eb;
  transition: width 0.3s ease;
  overflow: hidden;
  flex-shrink: 0;
  padding-top: 60px;
}

.sidebar.show {
  width: 260px;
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
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
  position: relative;
  z-index: 100;
}

.nav-left {
  display: flex;
  gap: 8px;
}

.menu-btn {
  font-size: 20px;
  background: none;
  border: none;
  cursor: pointer;
  color: #333;
}

.nav-title {
  font-size: 15px;
  font-weight: 500;
}

.top-right-btn {
  background: none;
  border: none;
  font-size: 18px;
  cursor: pointer;
  color: #333;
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
  max-width: 75%;
  line-height: 1.5;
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
  padding: 12px 16px 20px;
  background: #fff;
}

.function-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 8px;
}

.tag-btn {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  white-space: nowrap;
  background: #f5f7fa;
  border: 1px solid #e5e6eb;
  border-radius: 12px;
  padding: 6px 10px;
  font-size: 12px;
  color: #333;
  cursor: pointer;
}

.tag-btn i {
  font-size: 12px;
}

.input-wrapper {
  display: flex;
  align-items: center;
  background: #f5f5f5;
  border-radius: 12px;
  padding: 8px 12px;
  border: 1px solid #eee;
}

.icon-btn {
  background: none;
  border: none;
  font-size: 18px;
  color: #666;
  cursor: pointer;
  padding: 0 6px;
  flex-shrink: 0;
}

.right-icons {
  display: flex;
}

.send-icon {
  color: #fff;
  background-color: #2d8cf0;
  border-radius: 50%;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.message-input {
  flex: 1;
  border: none;
  background: transparent;
  outline: none;
  font-size: 14px;
  padding: 8px 6px;
  min-width: 0;
}

.message-input::placeholder {
  color: #999;
}
</style>
