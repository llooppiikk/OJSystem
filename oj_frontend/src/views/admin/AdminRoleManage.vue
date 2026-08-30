<template>
  <div class="admin-layout">
    <AppSidebar />
    <div class="admin-content">
      <div class="page-card">
        <div class="page-header">
          <h2 class="page-title">角色管理</h2>
          <el-button type="primary" @click="openAddRole">添加角色</el-button>
        </div>

        <el-table :data="roles" v-loading="loading" stripe>
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column prop="name" label="角色名" width="180" />
          <el-table-column prop="description" label="描述" min-width="200" />
          <el-table-column label="操作" width="320" align="center">
            <template #default="{ row }">
              <el-button size="small" type="primary" link @click="openEditRole(row)">编辑</el-button>
              <el-button size="small" type="success" link @click="openAssignPermission(row)">分配权限</el-button>
              <el-button size="small" type="warning" link @click="openAssignUser(row)">分配用户</el-button>
              <el-popconfirm title="确定删除？" @confirm="handleDeleteRole(row.id)">
                <template #reference>
                  <el-button size="small" type="danger" link>删除</el-button>
                </template>
              </el-popconfirm>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <!-- 添加/编辑角色 -->
    <el-dialog v-model="roleDialog" :title="editingRole ? '编辑角色' : '添加角色'" width="400px">
      <el-form :model="roleForm" label-width="80px">
        <el-form-item label="名称">
          <el-input v-model="roleForm.name" placeholder="角色名" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="roleForm.description" placeholder="角色描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roleDialog = false">取消</el-button>
        <el-button type="primary" :loading="roleSaving" @click="handleSaveRole">保存</el-button>
      </template>
    </el-dialog>

    <!-- 分配权限 -->
    <el-dialog v-model="permDialog" title="分配权限" width="500px">
      <el-checkbox-group v-model="selectedPerms">
        <el-checkbox v-for="p in allPermissions" :key="p.id" :label="p.id" :value="p.id">
          {{ p.name }} <span style="color:#909399;font-size:12px">{{ p.description }}</span>
        </el-checkbox>
      </el-checkbox-group>
      <template #footer>
        <el-button @click="permDialog = false">取消</el-button>
        <el-button type="primary" :loading="permSaving" @click="handleSavePerms">保存</el-button>
      </template>
    </el-dialog>

    <!-- 分配用户 -->
    <el-dialog v-model="userDialog" title="分配用户" width="550px">
      <div class="user-search">
        <el-input v-model="userKeyword" placeholder="搜索用户名" clearable @keyup.enter="handleSearchUsers" style="width:240px" />
        <el-button type="primary" @click="handleSearchUsers" style="margin-left:8px">搜索</el-button>
      </div>
      <!-- 已分配该角色的用户 -->
      <div v-if="assignedUsers.length" style="margin-top:16px">
        <h4 style="margin-bottom:8px;color:#606266">已分配用户</h4>
        <el-table :data="assignedUsers" stripe size="small" max-height="200">
          <el-table-column prop="id" label="用户ID" width="80" />
          <el-table-column prop="username" label="用户名" min-width="160" />
          <el-table-column prop="email" label="邮箱" min-width="180" />
          <el-table-column label="操作" width="80" align="center">
            <template #default="{ row: userRow }">
              <el-popconfirm title="确定移除该用户角色？" @confirm="handleRemoveUserFromRole(userRow.id)">
                <template #reference>
                  <el-button size="small" type="danger" link>移除</el-button>
                </template>
              </el-popconfirm>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <!-- 搜索结果 -->
      <div style="margin-top:16px">
        <h4 style="margin-bottom:8px;color:#606266">搜索结果</h4>
        <el-table :data="searchedUsers" stripe size="small" max-height="200">
          <el-table-column prop="id" label="用户ID" width="80" />
          <el-table-column prop="username" label="用户名" min-width="160" />
          <el-table-column prop="email" label="邮箱" min-width="180" />
          <el-table-column label="操作" width="80" align="center">
            <template #default="{ row: userRow }">
              <el-button size="small" type="primary" @click="handleAssignUserToRole(userRow.id)">分配</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div v-if="searchedUsers && searchedUsers.length === 0 && userSearched" style="text-align:center;color:#909399;padding:20px">
          未找到匹配用户
        </div>
      </div>
      <template #footer>
        <el-button @click="userDialog = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getRoleList, getPermissionList, addRole, updateRole, deleteRole, addPermissionToRole, addRoleToUser, removeRoleFromUser, getRolePermissions, getRoleUsers, searchUsers } from '../../api/admin'
import { ElMessage } from 'element-plus'
import AppSidebar from '../../components/layout/AppSidebar.vue'

const roles = ref([])
const allPermissions = ref([])
const loading = ref(false)

// 角色对话框
const roleDialog = ref(false)
const editingRole = ref(null)
const roleSaving = ref(false)
const roleForm = reactive({ name: '', description: '' })

// 权限对话框
const permDialog = ref(false)
const currentRoleId = ref(null)
const selectedPerms = ref([])
const permSaving = ref(false)

async function fetchRoles() {
  loading.value = true
  try {
    const res = await getRoleList()
    roles.value = (res.data || []).filter(r => r.name !== 'super-admin')
  } catch {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

async function fetchPermissions() {
  try {
    const res = await getPermissionList()
    allPermissions.value = res.data || []
  } catch {
    // handled by interceptor
  }
}

function openAddRole() {
  editingRole.value = null
  roleForm.name = ''
  roleForm.description = ''
  roleDialog.value = true
}

function openEditRole(row) {
  editingRole.value = row
  roleForm.name = row.name
  roleForm.description = row.description
  roleDialog.value = true
}

async function handleSaveRole() {
  if (!roleForm.name) {
    ElMessage.warning('请输入角色名')
    return
  }
  roleSaving.value = true
  try {
    if (editingRole.value) {
      await updateRole({ id: editingRole.value.id, ...roleForm })
      ElMessage.success('更新成功')
    } else {
      await addRole(roleForm.name, roleForm.description)
      ElMessage.success('添加成功')
    }
    roleDialog.value = false
    fetchRoles()
  } catch {
    // handled by interceptor
  } finally {
    roleSaving.value = false
  }
}

async function handleDeleteRole(id) {
  try {
    await deleteRole(id)
    ElMessage.success('删除成功')
    fetchRoles()
  } catch {
    // handled by interceptor
  }
}

async function openAssignPermission(row) {
  currentRoleId.value = row.id
  permDialog.value = true
  // 加载已有权限并默认勾选
  try {
    const res = await getRolePermissions(row.id)
    selectedPerms.value = (res.data || []).map(p => p.id)
  } catch {
    selectedPerms.value = []
  }
}

async function handleSavePerms() {
  permSaving.value = true
  try {
    for (const permId of selectedPerms.value) {
      await addPermissionToRole(currentRoleId.value, permId)
    }
    ElMessage.success('权限分配成功')
    permDialog.value = false
  } catch {
    // handled by interceptor
  } finally {
    permSaving.value = false
  }
}

// 用户分配
const userDialog = ref(false)
const currentAssignRoleId = ref(null)
const userKeyword = ref('')
const searchedUsers = ref([])
const assignedUsers = ref([])
const userSearched = ref(false)

function openAssignUser(row) {
  currentAssignRoleId.value = row.id
  userKeyword.value = ''
  searchedUsers.value = []
  assignedUsers.value = []
  userSearched.value = false
  userDialog.value = true
  fetchAssignedUsers()
}

async function fetchAssignedUsers() {
  try {
    const res = await getRoleUsers(currentAssignRoleId.value)
    assignedUsers.value = res.data || []
  } catch { /* ignore */ }
}

async function handleSearchUsers() {
  if (!userKeyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }
  try {
    const res = await searchUsers(userKeyword.value.trim())
    searchedUsers.value = res.data || []
    userSearched.value = true
  } catch {
    searchedUsers.value = []
    userSearched.value = true
  }
}

async function handleAssignUserToRole(userId) {
  try {
    await addRoleToUser(currentAssignRoleId.value, userId)
    ElMessage.success('角色分配成功')
    fetchAssignedUsers()
  } catch { /* handled by interceptor */ }
}

async function handleRemoveUserFromRole(userId) {
  try {
    await removeRoleFromUser(currentAssignRoleId.value, userId)
    ElMessage.success('角色已移除')
    fetchAssignedUsers()
  } catch { /* handled by interceptor */ }
}

onMounted(() => {
  fetchRoles()
  fetchPermissions()
})
</script>

<style scoped>
.user-search {
  display: flex;
  align-items: center;
}
</style>
