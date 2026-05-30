import request from './request'

// 题目列表（分页）
export function getProblemList(params) {
  return request.post('/problem/list', params)
}

// 题目详情
export function getProblemDetail(id) {
  return request.get(`/problem/${id}`)
}

// 获取测试样例
export function getProblemTestCases(pid) {
  return request.get('/problem/test-cases', { params: { pid } })
}
