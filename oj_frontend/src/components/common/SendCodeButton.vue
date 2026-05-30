<template>
  <el-button
    :disabled="counting || !email"
    @click="sendCode"
    :loading="loading"
  >
    {{ counting ? `${countdown}s 后重发` : '发送验证码' }}
  </el-button>
</template>

<script setup>
import { ref } from 'vue'
import { sendEmailCode } from '../../api/auth'
import { ElMessage } from 'element-plus'

const props = defineProps({
  email: { type: String, required: true },
  businessType: { type: String, required: true }
})

const loading = ref(false)
const counting = ref(false)
const countdown = ref(0)
let timer = null

async function sendCode() {
  if (!props.email) {
    ElMessage.warning('请输入邮箱')
    return
  }
  loading.value = true
  try {
    await sendEmailCode(props.email, props.businessType)
    ElMessage.success('验证码已发送')
    counting.value = true
    countdown.value = 60
    timer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        clearInterval(timer)
        counting.value = false
      }
    }, 1000)
  } catch {
    // error handled by interceptor
  } finally {
    loading.value = false
  }
}
</script>
