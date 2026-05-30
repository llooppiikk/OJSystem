<template>
  <div class="auth-container">
    <el-card class="auth-card">
      <h2 class="auth-title">登录</h2>
      <el-tabs v-model="loginMode" class="auth-tabs">
        <el-tab-pane label="密码登录" name="password">
          <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-width="0">
            <el-form-item prop="identification">
              <el-input v-model="passwordForm.identification" placeholder="用户名 / 邮箱 / 手机号" size="large" />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="passwordForm.password" type="password" placeholder="密码" size="large" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" size="large" style="width:100%" :loading="loading" @click="handlePasswordLogin">
                登录
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="验证码登录" name="emailCode">
          <el-form :model="emailForm" label-width="0">
            <el-form-item>
              <el-input v-model="emailForm.email" placeholder="邮箱" size="large" />
            </el-form-item>
            <el-form-item>
              <div style="display:flex;gap:12px;width:100%">
                <el-input v-model="emailForm.emailCode" placeholder="验证码" size="large" style="flex:1" />
                <SendCodeButton :email="emailForm.email" business-type="login" />
              </div>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" size="large" style="width:100%" :loading="loading" @click="handleEmailLogin">
                登录
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
      <div class="auth-links">
        <router-link to="/register">没有账号？去注册</router-link>
        <router-link to="/forgot-password">忘记密码</router-link>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '../../stores/auth'
import { ElMessage } from 'element-plus'
import SendCodeButton from '../../components/common/SendCodeButton.vue'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const loginMode = ref('password')
const loading = ref(false)
const passwordFormRef = ref(null)

const passwordForm = reactive({
  identification: '',
  password: ''
})

const passwordRules = {
  identification: [{ required: true, message: '请输入用户名/邮箱/手机号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const emailForm = reactive({
  email: '',
  emailCode: ''
})

async function handlePasswordLogin() {
  const valid = await passwordFormRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await authStore.loginAction(passwordForm.identification, passwordForm.password)
    ElMessage.success('登录成功')
    const redirect = route.query.redirect || '/problem/list'
    router.push(redirect)
  } catch {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

async function handleEmailLogin() {
  if (!emailForm.email || !emailForm.emailCode) {
    ElMessage.warning('请填写完整信息')
    return
  }
  loading.value = true
  try {
    await authStore.loginByEmailCodeAction(emailForm.email, emailForm.emailCode)
    ElMessage.success('登录成功')
    const redirect = route.query.redirect || '/problem/list'
    router.push(redirect)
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

.auth-tabs {
  margin-bottom: 8px;
}

.auth-links {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
}

.auth-links a {
  color: #409eff;
}
</style>
