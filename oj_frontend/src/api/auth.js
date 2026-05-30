import request from './request'

// 发送邮箱验证码
export function sendEmailCode(email, businessType) {
  return request.post('/send-email-code', { email, businessType })
}

// 注册
export function register(data) {
  return request.post('/register', data)
}

// 用户名/邮箱/手机号 + 密码登录
export function login(identification, password) {
  return request.post('/login', { identification, password })
}

// 邮箱验证码登录
export function loginByEmailCode(email, emailCode) {
  return request.post('/login-by-email-code', { email, emailCode })
}

// 通过邮箱重置密码
export function updatePasswordByEmail(data) {
  return request.post('/update-password-by-email', data)
}

// 登出
export function logout() {
  return request.get('/logout')
}
