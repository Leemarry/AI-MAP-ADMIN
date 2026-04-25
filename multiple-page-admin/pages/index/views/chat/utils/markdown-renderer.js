import { markRaw } from 'vue'
import MarkdownIt from 'markdown-it'
import hljs from 'highlight.js'
import 'highlight.js/styles/github.css'

/**
 * 使用 markRaw 包裹 MarkdownIt 实例
 * 避免 Vue 深度响应式代理，减少高频修改时的性能开销
 * 对应优化策略第 4 条
 */
export const md = markRaw(new MarkdownIt({
  html: false,
  linkify: true,
  typographer: true,
  highlight(str, lang) {
    if (lang && hljs.getLanguage(lang)) {
      try {
        return '<pre class="hljs"><code>' +
          hljs.highlight(str, { language: lang, ignoreIllegals: true }).value +
          '</code></pre>'
      } catch (_) {}
    }
    return '<pre class="hljs"><code>' + md.utils.escapeHtml(str) + '</code></pre>'
  }
}))

/**
 * Markdown 渲染缓存机制
 * 避免每次字符更新都重新渲染整个 Markdown
 * 对应优化策略第 3 条
 */
export const markdownCache = new Map()

/**
 * 渲染 Markdown 文本为 HTML（带缓存）
 * @param {string} text - 原始文本
 * @returns {string} 渲染后的 HTML
 */
export const renderMarkdown = (text) => {
  if (!text) return ''
  
  // 使用缓存避免重复渲染相同内容
  const cacheKey = text.length
  if (markdownCache.has(cacheKey) && markdownCache.get(cacheKey).text === text) {
    return markdownCache.get(cacheKey).html
  }
  
  const html = md.render(text)
  markdownCache.set(cacheKey, { text, html })
  
  return html
}

/**
 * 清空 Markdown 缓存
 */
export const clearMarkdownCache = () => {
  markdownCache.clear()
}
