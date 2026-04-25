// ============================================================
// 语音识别（修复版：状态锁 + 防重复启动）
// ============================================================
let speechRecognition = null
let isRecordingActive = false // 唯一状态源

const initSpeechRecognition = () => {
  const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition
  if (!SpeechRecognition) return null

  const recognition = new SpeechRecognition()
  recognition.lang = 'zh-CN'
  recognition.continuous = true
  recognition.interimResults = true

  recognition.onresult = (e) => {
    let interimText = ''
    let finalTranscript = ''
    for (let i = e.resultIndex; i < e.results.length; i++) {
      const transcript = e.results[i][0].transcript
      if (e.results[i].isFinal) {
        finalTranscript += transcript + ' '
      } else {
        interimText = transcript
      }
    }
    
    // 安全更新输入框
    if (inputBox.value) {
      inputBox.value.value = (finalTranscript + interimText).trim()
      hasText.value = inputBox.value.value.trim().length > 0
      autoResizeTextarea()
    }
  }

  recognition.onerror = (err) => {
    console.error('语音识别错误:', err)
    if (isRecordingActive) {
      stopRecording()
    }
  }

  recognition.onend = () => {
    // 只有在明确需要继续录音时才重启，避免死循环
    if (isRecordingActive) {
      try {
        recognition.start()
      } catch (e) {
        console.warn('语音识别自动重启失败，已停止:', e)
        isRecordingActive = false
      }
    }
  }

  return recognition
}

const toggleVoiceRecording = () => {
  isRecordingActive ? stopRecording() : startRecording()
}

const startRecording = () => {
  // 1. 防重复启动锁
  if (isRecordingActive) return

  // 2. 懒初始化
  if (!speechRecognition) {
    speechRecognition = initSpeechRecognition()
    if (!speechRecognition) {
      alert('你的浏览器不支持语音转文字，请使用 Chrome / Edge 浏览器')
      return
    }
  }

  // 3. 状态更新
  isRecordingActive = true
  isRecording.value = true
  hasText.value = false

  // 4. 安全启动：先尝试停止（防止残留状态），再启动
  try {
    speechRecognition.stop()
  } catch (e) {}

  setTimeout(() => {
    try {
      speechRecognition.start()
    } catch (err) {
      console.error('语音识别启动失败:', err)
      isRecordingActive = false
      isRecording.value = false
      alert('语音启动失败，请重试')
    }
  }, 100)
}

const stopRecording = () => {
  // 1. 先更新状态，切断 onend 里的自动重启
  isRecordingActive = false
  isRecording.value = false

  // 2. 安全停止
  if (speechRecognition) {
    try {
      speechRecognition.stop()
    } catch (err) {
      console.warn('语音识别停止警告:', err)
    }
  }

  // 3. 更新 UI
  updateButtonVisibility()
  if (inputBox.value?.value.trim()) {
    autoResizeTextarea()
  }
}