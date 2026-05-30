import request from './request'

// 比赛列表
export function getContestList(params) {
  return request.get('/contest/list', { params })
}

// 比赛详情
export function getContestDetail(id) {
  return request.get(`/contest/${id}`)
}

// 报名比赛
export function registerContest(contestId) {
  return request.post('/contest/register', null, { params: { contestId } })
}

// 获取比赛题目列表
export function getContestProblems(contestId) {
  return request.get('/contest/problem', { params: { contestId } })
}

// 比赛中提交代码
export function submitContestCode(contestId, data) {
  return request.post(`/contest/${contestId}/submit`, data)
}

// 比赛排行榜
export function getContestRanking(contestId) {
  return request.get(`/contest/${contestId}/ranking`)
}

// 获取当前用户在比赛中的剩余时间（秒）
export function getMyRemainingTime(contestId) {
  return request.get(`/contest/${contestId}/my-time`)
}
