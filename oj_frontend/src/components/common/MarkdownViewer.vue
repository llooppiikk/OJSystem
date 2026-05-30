<template>
  <div class="markdown-viewer" v-html="renderedHtml"></div>
</template>

<script setup>
import { computed } from 'vue'
import { marked } from 'marked'
import hljs from 'highlight.js'
import 'highlight.js/styles/github.css'

const props = defineProps({
  content: { type: String, default: '' }
})

marked.setOptions({
  highlight(code, lang) {
    if (lang && hljs.getLanguage(lang)) {
      return hljs.highlight(code, { language: lang }).value
    }
    return hljs.highlightAuto(code).value
  },
  breaks: true
})

const renderedHtml = computed(() => {
  if (!props.content) return ''
  return marked.parse(props.content)
})
</script>

<style scoped>
.markdown-viewer {
  line-height: 1.8;
  color: #303133;
}

.markdown-viewer :deep(h1) { font-size: 22px; margin: 16px 0 8px; }
.markdown-viewer :deep(h2) { font-size: 18px; margin: 14px 0 6px; }
.markdown-viewer :deep(h3) { font-size: 16px; margin: 12px 0 4px; }

.markdown-viewer :deep(pre) {
  background: #f5f7fa;
  padding: 12px;
  border-radius: 4px;
  overflow-x: auto;
  font-size: 14px;
  border: 1px solid #e4e7ed;
}

.markdown-viewer :deep(code) {
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 13px;
}

.markdown-viewer :deep(pre code) {
  background: none;
  padding: 0;
}

.markdown-viewer :deep(p) {
  margin: 4px 0;
}

.markdown-viewer :deep(ul), .markdown-viewer :deep(ol) {
  padding-left: 24px;
}

.markdown-viewer :deep(blockquote) {
  border-left: 3px solid #dcdfe6;
  padding-left: 12px;
  color: #909399;
  margin: 8px 0;
}

.markdown-viewer :deep(table) {
  border-collapse: collapse;
  width: 100%;
  margin: 8px 0;
}

.markdown-viewer :deep(th), .markdown-viewer :deep(td) {
  border: 1px solid #dcdfe6;
  padding: 6px 12px;
  text-align: left;
}

.markdown-viewer :deep(th) {
  background: #f5f7fa;
  font-weight: 500;
}

.markdown-viewer :deep(img) {
  max-width: 100%;
}
</style>
