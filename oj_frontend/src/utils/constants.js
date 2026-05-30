// 判题状态
export const JUDGE_STATUS = {
  PENDING: 'PENDING',
  JUDGING: 'JUDGING',
  COMPLETED: 'COMPLETED'
}

export const JUDGE_RESULT = {
  AC: 'AC',
  WA: 'WA',
  TLE: 'TLE',
  MLE: 'MLE',
  RE: 'RE',
  CE: 'CE'
}

export const JUDGE_STATUS_MAP = {
  // 短码（自定义字段 getName）
  AC: { label: 'Accepted', type: 'success' },
  WA: { label: 'Wrong Answer', type: 'danger' },
  TLE: { label: 'Time Limit Exceeded', type: 'warning' },
  MLE: { label: 'Memory Limit Exceeded', type: 'warning' },
  RE: { label: 'Runtime Error', type: 'danger' },
  CE: { label: 'Compile Error', type: 'info' },
  SE: { label: 'System Error', type: 'danger' },
  Pending: { label: '等待中', type: 'info' },
  Judging: { label: '判题中', type: 'warning' },
  // 枚举常量名（Jackson 默认序列化用 Enum.name()）
  ACCEPTED: { label: 'Accepted', type: 'success' },
  WRONG_ANSWER: { label: 'Wrong Answer', type: 'danger' },
  TIME_LIMIT_EXCEEDED: { label: 'Time Limit Exceeded', type: 'warning' },
  MEMORY_LIMIT_EXCEEDED: { label: 'Memory Limit Exceeded', type: 'warning' },
  RUNTIME_ERROR: { label: 'Runtime Error', type: 'danger' },
  COMPILE_ERROR: { label: 'Compile Error', type: 'info' },
  SYSTEM_ERROR: { label: 'System Error', type: 'danger' },
  PENDING: { label: 'Pending', type: 'info' },
  JUDGING: { label: 'Judging', type: 'warning' },
  COMPLETED: { label: 'Completed', type: 'success' }
}

export const JUDGE_COLOR_MAP = {
  AC: { color: '#67C23A', bg: '#f0f9eb' },
  WA: { color: '#F56C6C', bg: '#fef0f0' },
  TLE: { color: '#E6A23C', bg: '#fdf6ec' },
  MLE: { color: '#E6A23C', bg: '#fdf6ec' },
  RE: { color: '#F56C6C', bg: '#fef0f0' },
  CE: { color: '#909399', bg: '#f5f5f5' },
  SE: { color: '#F56C6C', bg: '#fef0f0' },
  Pending: { color: '#909399', bg: '#f5f5f5' },
  Judging: { color: '#E6A23C', bg: '#fdf6ec' },
  ACCEPTED: { color: '#67C23A', bg: '#f0f9eb' },
  WRONG_ANSWER: { color: '#F56C6C', bg: '#fef0f0' },
  TIME_LIMIT_EXCEEDED: { color: '#E6A23C', bg: '#fdf6ec' },
  MEMORY_LIMIT_EXCEEDED: { color: '#E6A23C', bg: '#fdf6ec' },
  RUNTIME_ERROR: { color: '#F56C6C', bg: '#fef0f0' },
  COMPILE_ERROR: { color: '#909399', bg: '#f5f5f5' },
  SYSTEM_ERROR: { color: '#F56C6C', bg: '#fef0f0' },
  PENDING: { color: '#909399', bg: '#f5f5f5' },
  JUDGING: { color: '#E6A23C', bg: '#fdf6ec' },
  COMPLETED: { color: '#67C23A', bg: '#f0f9eb' }
}

export function getJudgeLabel(status) {
  return JUDGE_STATUS_MAP[status]?.label || status || '-'
}

export function getJudgeColor(status) {
  return JUDGE_COLOR_MAP[status]?.color || '#909399'
}

export function getJudgeBg(status) {
  return JUDGE_COLOR_MAP[status]?.bg || '#f5f5f5'
}

// 比赛状态
export const CONTEST_STATUS = {
  UPCOMING: 0,
  ACTIVE: 1,
  ENDED: 2
}

export const CONTEST_STATUS_MAP = {
  0: { label: '即将开始', type: 'info' },
  1: { label: '进行中', type: 'success' },
  2: { label: '已结束', type: '' }
}

// 比赛类型
export const CONTEST_TYPE = {
  ACM: 0,
  IOI: 1,
  OI: 2
}

export const CONTEST_TYPE_MAP = {
  0: 'ACM',
  1: 'IOI',
  2: 'OI'
}

// 比赛可见性
export const CONTEST_VISIBLE_MAP = {
  0: '公开',
  1: '私有',
  2: '密码保护'
}

// 题目难度
export const DIFFICULTY_MAP = {
  0: '入门',
  1: '简单',
  2: '中等',
  3: '较难',
  4: '困难',
  5: '极难',
  6: '地狱'
}

export const DIFFICULTY_COLORS = {
  0: '#67C23A',
  1: '#67C23A',
  2: '#E6A23C',
  3: '#E6A23C',
  4: '#F56C6C',
  5: '#F56C6C',
  6: '#909399'
}

// 题目状态
export const PROBLEM_STATUS = {
  PUBLIC: '0',
  PRIVATE: '1',
  IN_CONTEST: '3'
}

// 支持的编程语言
export const LANGUAGES = [
  { label: 'Java', value: 'Java' },
  { label: 'C', value: 'C' },
  { label: 'C++', value: 'C++' },
  { label: 'Python', value: 'Python' }
]
