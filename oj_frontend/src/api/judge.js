import request from './request'

// 提交代码
export function submitCode(data) {
  return request.post('/judge/submit', data)
}

// 获取提交详情
export function getSubmissionDetail(submitId) {
  return request.get(`/judge/submission/${submitId}`)
}

// 提交记录列表（分页）
export function getSubmissionList(params) {
  return request.post('/judge/submission', params)
}

// 测试样例（运行样例不提交）
export function testSample(data) {
  return request.post('/judge/test-sample', data)
}
