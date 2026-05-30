<template>
  <div class="page-container">
    <div class="page-card" style="max-width:600px;margin:0 auto">
      <h2 class="page-title">个人中心</h2>

      <el-form label-width="100px" class="profile-form">
        <el-form-item label="用户名">
          <el-input :model-value="authStore.userInfo?.username" disabled />
        </el-form-item>

        <el-form-item label="邮箱">
          <template v-if="!editingEmail">
            <span>{{ authStore.userInfo?.email || '-' }}</span>
            <el-button type="primary" link size="small" style="margin-left:8px" @click="editingEmail = true">
              修改
            </el-button>
          </template>
          <div v-else style="display:flex;gap:8px;width:100%">
            <el-input v-model="newEmail" placeholder="新邮箱" style="flex:1" />
            <el-input v-model="emailCode" placeholder="验证码" style="width:120px" />
            <SendCodeButton :email="newEmail" business-type="change-email" />
            <el-button type="primary" size="small" :loading="savingEmail" @click="handleUpdateEmail">保存</el-button>
            <el-button size="small" @click="editingEmail = false">取消</el-button>
          </div>
        </el-form-item>

        <el-form-item label="头像">
          <el-avatar :size="64" :src="authStore.userInfo?.avatarUrl" />
          <div style="margin-left:12px">
            <el-input v-model="avatarUrl" placeholder="输入头像URL" style="width:260px" />
            <el-button type="primary" size="small" style="margin-top:8px" :loading="savingAvatar" @click="handleUpdateAvatar">
              更新头像
            </el-button>
          </div>
        </el-form-item>

        <el-form-item label="角色">
          <el-tag v-for="r in authStore.roles" :key="r" size="small" style="margin-right:4px">{{ r }}</el-tag>
          <span v-if="!authStore.roles?.length">普通用户</span>
        </el-form-item>

        <el-form-item label="Codeforces">
          <el-input :model-value="authStore.userInfo?.cfUsername" disabled />
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useAuthStore } from '../../stores/auth'
import { updateEmail, updateAvatar } from '../../api/user'
import { ElMessage } from 'element-plus'
import SendCodeButton from '../../components/common/SendCodeButton.vue'

const authStore = useAuthStore()

const editingEmail = ref(false)
const newEmail = ref('')
const emailCode = ref('')
const savingEmail = ref(false)

const avatarUrl = ref('')
const savingAvatar = ref(false)

async function handleUpdateEmail() {
  if (!newEmail.value || !emailCode.value) {
    ElMessage.warning('请填写完整信息')
    return
  }
  savingEmail.value = true
  try {
    await updateEmail({ newEmail: newEmail.value, emailVerificationCode: emailCode.value })
    ElMessage.success('邮箱更新成功')
    editingEmail.value = false
    await authStore.refreshUserInfo()
  } catch {
    // handled by interceptor
  } finally {
    savingEmail.value = false
  }
}

async function handleUpdateAvatar() {
  if (!avatarUrl.value.trim()) {
    ElMessage.warning('请输入头像URL')
    return
  }
  savingAvatar.value = true
  try {
    await updateAvatar(avatarUrl.value.trim())
    ElMessage.success('头像更新成功')
    await authStore.refreshUserInfo()
  } catch {
    // handled by interceptor
  } finally {
    savingAvatar.value = false
  }
}
</script>

<style scoped>
.profile-form {
  margin-top: 20px;
}

.profile-form .el-form-item {
  margin-bottom: 24px;
}
</style>
