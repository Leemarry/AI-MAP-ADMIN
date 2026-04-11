<template>
  <div class="chat-panel">
    <div class="chat-header">
      <span class="header-title">地图助手</span>
    </div>

    <div class="chat-messages" ref="messagesRef">
      <div
        v-for="msg in messages"
        :key="msg.id"
        :class="['message', msg.role]"
      >
        <div v-if="msg.type === 'text'" class="message-content">{{ msg.content }}</div>
      </div>
    </div>

    <div class="chat-input-area">
      <label class="attach-btn" title="上传文件">
        <input
          type="file"
          ref="fileInput"
          @change="handleFileUpload"
          accept=".json,.geojson,.jpg,.jpeg,.png"
          style="display:none"
        />
        &#128206;
      </label>
      <input
        type="text"
        v-model="inputText"
        @keypress.enter="sendMessage"
        :placeholder="placeholder"
        class="chat-input"
      />
      <button
        @click="sendMessage"
        :disabled="!inputText.trim()"
        class="send-btn"
      >发送</button>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted } from 'vue'
import { CHAT_CONFIG, chatService } from '../index.js'

const emit = defineEmits(['mapActions'])

const messages = ref([])
const inputText = ref('')
const messagesRef = ref(null)
const fileInput = ref(null)
const placeholder = CHAT_CONFIG.placeholder
const isLoading = ref(false)

let messageIdCounter = 0
const generateId = () => 'msg_' + Date.now() + '_' + (++messageIdCounter)

onMounted(() => {
  addMessage(CHAT_CONFIG.welcomeMessage, 'assistant', 'text')
})

const addMessage = (content, role, type = 'text', mapActions = []) => {
  messages.value.push({
    id: generateId(),
    role,
    type,
    content,
    mapActions,
    timestamp: new Date().toISOString()
  })
  nextTick(() => {
    if (messagesRef.value) {
      messagesRef.value.scrollTop = messagesRef.value.scrollHeight
    }
  })
}

const sendMessage = async () => {
  const text = inputText.value.trim()
  if (!text || isLoading.value) return

  addMessage(text, 'user', 'text')
  inputText.value = ''
  isLoading.value = true

  try {
    const response = await chatService.send(text)
    
    setTimeout(() => {
      addMessage(response.reply, 'assistant', 'text', response.actions || [])
      if (response.actions && response.actions.length > 0) {
        emit('mapActions', response.actions)
      }
      isLoading.value = false
    }, CHAT_CONFIG.aiResponseDelay)
  } catch (error) {
    addMessage('抱歉，发生了错误，请稍后重试。', 'assistant', 'text')
    isLoading.value = false
  }
}

const handleFileUpload = (event) => {
  const file = event.target.files[0]
  if (!file) return

  const validTypes = ['application/json', 'image/jpeg', 'image/png']
  if (!validTypes.includes(file.type)) {
    addMessage('只支持 .json、.geojson、.jpg、.png 格式的文件', 'assistant', 'text')
    fileInput.value.value = ''
    return
  }

  addMessage(`已上传文件：${file.name}`, 'user', 'text')

  const reader = new FileReader()
  reader.onload = (e) => {
    try {
      if (file.type === 'application/json') {
        const data = JSON.parse(e.target.result)
        addMessage(`已加载 ${file.name}，数据解析成功`, 'assistant', 'text')
      } else {
        addMessage('图片已上传，已生成标注点', 'assistant', 'text')
      }
    } catch {
      addMessage('文件解析失败，请检查格式是否正确', 'assistant', 'text')
    }
  }

  if (file.type.startsWith('image/')) {
    reader.readAsDataURL(file)
  } else {
    reader.readAsText(file)
  }

  fileInput.value.value = ''
}
</script>

<style scoped>
.chat-panel {
  width: 400px;
  min-width: 360px;
  display: flex;
  flex-direction: column;
  background-color: #ffffff;
  border-right: 1px solid #e5e7eb;
}

.chat-header {
  padding: 16px 20px;
  border-bottom: 1px solid #e5e7eb;
  background-color: #f9fafb;
}

.header-title {
  font-size: 15px;
  font-weight: 600;
  color: #374151;
}

.chat-messages {
  flex: 1;
  padding: 16px;
  overflow-y: auto;
}

.message {
  margin-bottom: 12px;
  display: flex;
}

.message.user {
  justify-content: flex-end;
}

.message.assistant {
  justify-content: flex-start;
}

.message-content {
  max-width: 85%;
  padding: 10px 14px;
  font-size: 14px;
  line-height: 1.6;
  border-radius: 6px;
  word-break: break-word;
}

.message.user .message-content {
  background-color: #2563eb;
  color: #ffffff;
  border-bottom-right-radius: 2px;
}

.message.assistant .message-content {
  background-color: #f3f4f6;
  color: #374151;
  border-bottom-left-radius: 2px;
}

.chat-input-area {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  gap: 8px;
  border-top: 1px solid #e5e7eb;
  background-color: #fafafa;
}

.attach-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f3f4f6;
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  cursor: pointer;
  font-size: 16px;
  transition: background-color 0.15s;
  flex-shrink: 0;
}

.attach-btn:hover {
  background-color: #e5e7eb;
}

.chat-input {
  flex: 1;
  padding: 9px 14px;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  font-size: 14px;
  color: #374151;
  transition: border-color 0.15s;
  background-color: #fff;
}

.chat-input:focus {
  border-color: #2563eb;
}

.send-btn {
  padding: 9px 20px;
  background-color: #2563eb;
  color: #ffffff;
  font-size: 14px;
  font-weight: 500;
  border-radius: 6px;
  transition: background-color 0.15s;
  white-space: nowrap;
}

.send-btn:hover:not(:disabled) {
  background-color: #1d4ed8;
}

.send-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
</style>
