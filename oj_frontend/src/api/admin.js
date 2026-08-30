import request from './request'

// ===== 题目管理 =====
export function getAdminProblemList(params) {
  return request.post('/admin/problem/list', params)
}

export function addProblem(data) {
  return request.post('/admin/problem', data)
}

export function updateProblem(data) {
  return request.put('/admin/problem', data)
}

export function deleteProblem(id) {
  return request.delete(`/admin/problem/${id}`)
}

export function addTagToProblem(pid, tagId) {
  return request.put('/admin/problem/add-tag-to-problem', null, { params: { pid, tagId } })
}

export function deleteTagFromProblem(pid, tagId) {
  return request.delete('/admin/problem/delete-tag-from-problem', { params: { pid, tagId } })
}

export function addTestCase(data) {
  return request.post('/admin/problem/add-test-case', data)
}

export function deleteTestCase(id) {
  return request.delete('/admin/problem/delete-test-case', { params: { id } })
}

// ===== 标签管理 =====
export function getAllTags() {
  return request.get('/admin/problem/tag/list')
}

export function createTag(name) {
  return request.post('/admin/problem/tag', null, { params: { name } })
}

export function deleteTag(id) {
  return request.delete(`/admin/problem/tag/${id}`)
}

// ===== 比赛管理 =====
export function createContest(data) {
  return request.post('/admin/contest', data)
}

export function getAdminContestList(params) {
  return request.get('/admin/contest/list', { params })
}

export function updateContest(data) {
  return request.put('/admin/contest', data)
}

export function deleteContest(id) {
  return request.delete(`/admin/contest/${id}`)
}

export function addProblemToContest(contestId, pid, displayId) {
  return request.post('/admin/contest/add-problem-to-contest', null, {
    params: { contestId, pid, displayId }
  })
}

export function removeProblemFromContest(contestId, pid) {
  return request.delete('/admin/contest/remove-problem-from-contest', { params: { contestId, pid } })
}

// ===== 权限管理 =====
export function addRole(roleName, description) {
  return request.post('/admin/auth/role', null, { params: { roleName, description } })
}

export function updateRole(data) {
  return request.put('/admin/auth/role', data)
}

export function deleteRole(id) {
  return request.delete('/admin/auth/role', { params: { id } })
}

export function getRoleList() {
  return request.get('/admin/auth/role')
}

export function getPermissionList() {
  return request.get('/admin/auth/permission')
}

export function addPermissionToRole(roleId, permissionId) {
  return request.post('/admin/auth/add-permission-to-role', null, { params: { roleId, permissionId } })
}

export function addRoleToUser(roleId, userId) {
  return request.post('/admin/auth/add-role-to-user', null, { params: { roleId, userId } })
}

export function searchUsers(keyword) {
  return request.get('/admin/auth/user/search', { params: { keyword } })
}

export function removeRoleFromUser(roleId, userId) {
  return request.delete('/admin/auth/remove-role-from-user', { params: { roleId, userId } })
}

export function getRolePermissions(roleId) {
  return request.get(`/admin/auth/role/${roleId}/permissions`)
}

export function getRoleUsers(roleId) {
  return request.get(`/admin/auth/role/${roleId}/users`)
}
