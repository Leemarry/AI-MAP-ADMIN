<template>
  <div class="editor-view">
    <h1>代码编辑器</h1>
    <el-card>
      <div class="editor-container">
        <div class="editor-toolbar">
          <el-select v-model="language" style="width: 150px; margin-right: 12px;">
            <el-option label="JavaScript" value="javascript" />
            <el-option label="HTML" value="html" />
            <el-option label="CSS" value="css" />
            <el-option label="JSON" value="json" />
          </el-select>
          <el-button type="primary" @click="handleRun">运行代码</el-button>
          <el-button @click="handleClear">清空</el-button>
        </div>
        <textarea
          ref="editorRef"
          v-model="code"
          class="code-editor"
          placeholder="在此输入代码..."
        ></textarea>
        <div v-if="output" class="output-container">
          <div class="output-header">输出结果</div>
          <pre class="output">{{ output }}</pre>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'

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

<style scoped>
.editor-view h1 {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 20px;
  color: #1d1d1f;
}

.editor-container {
  max-width: 100%;
}

.editor-toolbar {
  margin-bottom: 16px;
  display: flex;
  align-items: center;
}

.code-editor {
  width: 100%;
  min-height: 300px;
  padding: 16px;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  font-size: 14px;
  line-height: 1.6;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  resize: vertical;
  background: #1e1e1e;
  color: #d4d4d4;
}

.code-editor:focus {
  outline: none;
  border-color: #409eff;
}

.output-container {
  margin-top: 16px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
}

.output-header {
  padding: 8px 16px;
  background: #f5f7fa;
  border-bottom: 1px solid #dcdfe6;
  font-weight: 600;
}

.output {
  padding: 16px;
  margin: 0;
  background: #fafafa;
  font-family: monospace;
  white-space: pre-wrap;
}
</style>
