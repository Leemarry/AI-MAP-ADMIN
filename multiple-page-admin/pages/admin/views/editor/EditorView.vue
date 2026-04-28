<template>
  <div class="editor-view">
    <BreadcrumbNav />

    <div class="page-header">
      <h1 class="page-title"><i class="fa-solid fa-code"></i>代码编辑器</h1>
      <p class="page-desc">在线编写和运行 JavaScript 代码，支持多种语言选择。</p>
    </div>

    <div class="page-card">
      <div class="editor-toolbar">
        <div class="toolbar-left">
          <el-select v-model="language" class="language-select">
            <el-option label="JavaScript" value="javascript" />
            <el-option label="HTML" value="html" />
            <el-option label="CSS" value="css" />
            <el-option label="JSON" value="json" />
          </el-select>
          <div class="toolbar-actions">
            <el-button type="primary" @click="handleRun">
              <i class="fa-solid fa-play"></i>
              运行代码
            </el-button>
            <el-button @click="handleClear">
              <i class="fa-solid fa-eraser"></i>
              清空
            </el-button>
          </div>
        </div>
      </div>

      <textarea
        ref="editorRef"
        v-model="code"
        class="code-editor"
        placeholder="在此输入代码..."
      ></textarea>

      <div v-if="output" class="output-container">
        <div class="output-header">
          <i class="fa-solid fa-terminal"></i>
          输出结果
        </div>
        <pre class="output">{{ output }}</pre>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import BreadcrumbNav from '@admin/components/BreadcrumbNav.vue'

const language = ref('javascript')
const code = ref(`// 示例代码
function greet(name) {
  return \`Hello, \${name}!\`;
}

console.log(greet('World'));
`)
const output = ref('')

const handleRun = () => {
  try {
    if (language.value === 'javascript') {
      const logs = []
      const originalLog = console.log
      console.log = (...args) => logs.push(args.join(' '))
      eval(code.value)
      console.log = originalLog
      output.value = logs.join('\n') || '代码执行完成'
    } else {
      output.value = '仅支持 JavaScript 执行'
    }
  } catch (e) {
    output.value = `错误: ${e.message}`
  }
}

const handleClear = () => {
  code.value = ''
  output.value = ''
}
</script>

<style scoped lang="scss">
.editor-view {
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(8px); }
  to { opacity: 1; transform: translateY(0); }
}

.page-header {
  margin-bottom: 24px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 8px 0;
  letter-spacing: -0.01em;
  display: flex;
  align-items: center;
  gap: 10px;

  i {
    color: var(--color-primary);
    font-size: 20px;
  }
}

.page-desc {
  font-size: 14px;
  color: var(--text-secondary);
  margin: 0;
}

.page-card {
  background: var(--bg-card);
  border: 1px solid var(--border-card);
  border-radius: $radius-lg;
  padding: 24px;
  box-shadow: var(--shadow-sm);
  transition: box-shadow 0.2s ease;

  &:hover {
    box-shadow: var(--shadow-md);
  }
}

.editor-toolbar {
  margin-bottom: 16px;
}

.toolbar-left {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.language-select {
  width: 160px;
}

.toolbar-actions {
  display: flex;
  gap: 8px;
}

.el-button {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.code-editor {
  width: 100%;
  min-height: 300px;
  padding: 16px;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  font-size: 14px;
  line-height: 1.6;
  border: 1px solid var(--border-input);
  border-radius: $radius-md;
  resize: vertical;
  background: var(--bg-input);
  color: var(--text-primary);
  transition: border-color 0.2s ease;

  &:focus {
    outline: none;
    border-color: var(--color-primary);
    box-shadow: 0 0 0 2px rgba(124, 58, 237, 0.1);
  }

  &::placeholder {
    color: var(--text-muted);
  }
}

.output-container {
  margin-top: 16px;
  border: 1px solid var(--border-card);
  border-radius: $radius-md;
  overflow: hidden;
}

.output-header {
  padding: 10px 16px;
  background: var(--bg-hover);
  border-bottom: 1px solid var(--border-card);
  font-weight: 600;
  font-size: 14px;
  color: var(--text-primary);
  display: flex;
  align-items: center;
  gap: 8px;

  i {
    color: var(--color-success);
  }
}

.output {
  padding: 16px;
  margin: 0;
  background: var(--bg-input);
  font-family: monospace;
  white-space: pre-wrap;
  color: var(--text-primary);
  font-size: 13px;
  line-height: 1.6;
}
</style>
