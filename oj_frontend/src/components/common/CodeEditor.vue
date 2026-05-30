<template>
  <div class="code-editor-wrapper">
    <div class="editor-toolbar">
      <el-select v-model="currentLanguage" size="small" style="width: 120px">
        <el-option
          v-for="lang in LANGUAGES"
          :key="lang.value"
          :label="lang.label"
          :value="lang.value"
        />
      </el-select>
    </div>
    <textarea
      ref="editorRef"
      class="code-textarea"
      :value="modelValue"
      @input="handleInput"
      :placeholder="`请输入 ${currentLanguage} 代码...`"
      spellcheck="false"
    ></textarea>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { LANGUAGES } from '../../utils/constants'

const props = defineProps({
  modelValue: { type: String, default: '' },
  language: { type: String, default: 'Java' }
})

const emit = defineEmits(['update:modelValue', 'update:language'])

const currentLanguage = ref(props.language)
const editorRef = ref(null)

watch(() => props.language, (val) => {
  currentLanguage.value = val
})

watch(currentLanguage, (val) => {
  emit('update:language', val)
})

function handleInput(e) {
  emit('update:modelValue', e.target.value)
}
</script>

<style scoped>
.code-editor-wrapper {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
}

.editor-toolbar {
  display: flex;
  align-items: center;
  padding: 8px 12px;
  background: #f5f7fa;
  border-bottom: 1px solid #dcdfe6;
}

.code-textarea {
  width: 100%;
  min-height: 400px;
  padding: 12px;
  border: none;
  outline: none;
  resize: vertical;
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 14px;
  line-height: 1.5;
  tab-size: 4;
  background: #1e1e1e;
  color: #d4d4d4;
}

.code-textarea::placeholder {
  color: #6a6a6a;
}
</style>
