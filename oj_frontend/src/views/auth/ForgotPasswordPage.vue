<template>
  <div class="auth-container">
    <el-card class="auth-card">
      <h2 class="auth-title">重置密码</h2>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="0">
        <el-form-item prop="email">
          <el-input v-model="form.email" placeholder="邮箱" size="large" />
        </el-form-item>
        <el-form-item prop="emailCode">
          <div style="display:flex;gap:12px;width:100%">
            <el-input v-model="form.emailCode" placeholder="邮箱验证码" size="large" style="flex:1" />
            <SendCodeButton :email="form.email" business-type="reset-password" />
          </div>
        </el-form-item>
        <el-form-item prop="newPassword">
          <el-input v-model="form.newPassword" type="password" placeholder="新密码 (6-64位)" size="large" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" style="width:100%" :loading="loading" @click="handleReset">
            重置密码
          </el-button>
        </el-form-item>
      </el-form>
      <div style="text-align:center;font-size:13px">
        <router-link to="/login" style="color:#409eff">返回登录</router-link>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { updatePasswordByEmail } from '../../api/auth'
import { ElMessage } from 'element-plus'
import SendCodeButton from '../../components/common/SendCodeButton.vue'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  email: '',
  emailCode: '',
  newPassword: ''
})

const rules = {
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ],
  emailCode: [{ required: true, message: '请输入验证码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 64, message: '密码长度6-64位', trigger: 'blur' }
  ]
}

async function handleReset() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await updatePasswordByEmail({
      email: form.email,
      emailCode: form.emailCode,
      newPassword: form.newPassword
    })
    ElMessage.success('密码重置成功，请登录')
    router.push('/login')
  } catch {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: calc(100vh - 56px - 50px);
  padding: 40px 20px;
}

.auth-card {
  width: 420px;
}

.auth-title {
  text-align: center;
  margin-bottom: 24px;
  font-size: 22px;
}
</style>
