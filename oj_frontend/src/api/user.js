import request from './request'

// 获取当前用户信息
export function getUserInfo() {
  return request.get('/user')
}

// 更新密码（已登录）
export function updatePassword(data) {
  return request.post('/update-password', data)
}

// 更新邮箱
export function updateEmail(data) {
  return request.put('/user/email', data)
}

// 更新头像
export function updateAvatar(avatarUrl) {
  return request.put('/user/avatar', null, { params: { avatarUrl } })
}
