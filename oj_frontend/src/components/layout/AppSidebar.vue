<template>
  <el-menu
    :default-active="activeMenu"
    router
    :collapse="false"
    class="admin-sidebar-menu"
  >
    <el-menu-item index="/admin/problem/manage">
      <el-icon><Document /></el-icon>
      <span>题目管理</span>
    </el-menu-item>
    <el-menu-item index="/admin/contest/manage">
      <el-icon><Trophy /></el-icon>
      <span>比赛管理</span>
    </el-menu-item>
    <el-menu-item v-if="authStore.roles.includes('super-admin')" index="/admin/auth/roles">
      <el-icon><Key /></el-icon>
      <span>角色管理</span>
    </el-menu-item>
  </el-menu>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useAuthStore } from '../../stores/auth'

const route = useRoute()
const authStore = useAuthStore()
const activeMenu = computed(() => {
  const path = route.path
  if (path.startsWith('/admin/problem')) return '/admin/problem/manage'
  if (path.startsWith('/admin/contest')) return '/admin/contest/manage'
  return path
})
</script>

<style scoped>
.admin-sidebar-menu {
  height: 100%;
  border-right: none;
}
</style>
