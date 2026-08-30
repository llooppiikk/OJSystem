<template>
  <el-header class="app-header">
    <div class="header-left">
      <router-link to="/problem/list" class="logo">OJcoder</router-link>
      <nav class="header-nav">
        <router-link to="/problem/list" active-class="active">题目</router-link>
        <router-link to="/contest/list" active-class="active">比赛</router-link>
        <router-link to="/submission/list" active-class="active">提交记录</router-link>
        <template v-if="authStore.isAdmin">
          <el-dropdown trigger="hover">
            <span class="admin-menu-trigger">
              管理 <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <router-link to="/admin/problem/manage">
                  <el-dropdown-item>题目管理</el-dropdown-item>
                </router-link>
                <router-link to="/admin/contest/manage">
                  <el-dropdown-item>比赛管理</el-dropdown-item>
                </router-link>
                <router-link v-if="authStore.roles.includes('super-admin')" to="/admin/auth/roles">
                  <el-dropdown-item>角色管理</el-dropdown-item>
                </router-link>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
      </nav>
    </div>
    <div class="header-right">
      <template v-if="authStore.isLoggedIn">
        <el-dropdown trigger="hover">
          <span class="user-info">
            <el-avatar :size="32" :src="authStore.userInfo?.avatarUrl" />
            <span class="username">{{ authStore.username }}</span>
            <el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <router-link to="/user/profile">
                <el-dropdown-item>个人中心</el-dropdown-item>
              </router-link>
              <router-link to="/user/change-password">
                <el-dropdown-item>修改密码</el-dropdown-item>
              </router-link>
              <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </template>
      <template v-else>
        <router-link to="/login">
          <el-button type="primary" size="small">登录</el-button>
        </router-link>
        <router-link to="/register" style="margin-left: 8px">
          <el-button size="small">注册</el-button>
        </router-link>
      </template>
    </div>
  </el-header>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useAuthStore } from '../../stores/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const authStore = useAuthStore()

function handleLogout() {
  authStore.logout()
  ElMessage.success('已退出登录')
  router.push('/login')
}
</script>

<style scoped>
.app-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 56px;
  background: #fff;
  border-bottom: 1px solid #e8eaed;
  padding: 0 24px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 36px;
}

.logo {
  font-size: 20px;
  font-weight: 800;
  color: #409eff;
  letter-spacing: -0.5px;
}

.logo:hover {
  color: #337ecc;
}

.header-nav {
  display: flex;
  gap: 4px;
}

.header-nav a,
.admin-menu-trigger {
  font-size: 14px;
  color: #606266;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 6px;
  transition: all 0.2s;
}

.header-nav a:hover,
.admin-menu-trigger:hover {
  color: #409eff;
  background: #ecf5ff;
}

.header-nav a.active {
  color: #409eff;
  font-weight: 500;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 6px;
  transition: background 0.2s;
}

.user-info:hover {
  background: #f5f7fa;
}

.username {
  font-size: 14px;
  color: #303133;
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
