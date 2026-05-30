import dayjs from 'dayjs'

export function formatTime(time) {
  if (!time) return '-'
  return dayjs(time).format('YYYY-MM-DD HH:mm:ss')
}

export function formatDuration(minutes) {
  if (!minutes && minutes !== 0) return '-'
  const h = Math.floor(minutes / 60)
  const m = minutes % 60
  if (h > 0) return `${h}h ${m}m`
  return `${m}m`
}

export function formatMemory(kb) {
  if (!kb && kb !== 0) return '-'
  if (kb >= 1024) return (kb / 1024).toFixed(1) + ' MB'
  return kb + ' KB'
}

export function formatSeconds(totalSeconds) {
  if (!totalSeconds && totalSeconds !== 0) return '-'
  const h = Math.floor(totalSeconds / 3600)
  const m = Math.floor((totalSeconds % 3600) / 60)
  const s = totalSeconds % 60
  if (h > 0) return `${h}h ${m}m ${s}s`
  if (m > 0) return `${m}m ${s}s`
  return `${s}s`
}

export function formatTimeUsed(ms) {
  if (!ms && ms !== 0) return '-'
  if (ms >= 1000) return (ms / 1000).toFixed(2) + ' s'
  return ms + ' ms'
}

export function countdownFrom(endTime) {
  const now = dayjs()
  const end = dayjs(endTime)
  const diff = end.diff(now, 'second')
  if (diff <= 0) return '已结束'
  const h = Math.floor(diff / 3600)
  const m = Math.floor((diff % 3600) / 60)
  const s = diff % 60
  return `${String(h).padStart(2, '0')}:${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
}
