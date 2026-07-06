export const AQI_LEVELS = [
  { value: 1, label: '一级 · 优', shortLabel: '优', type: 'success', color: '#2f855a' },
  { value: 2, label: '二级 · 良', shortLabel: '良', type: 'success', color: '#7aa95c' },
  { value: 3, label: '三级 · 轻度污染', shortLabel: '轻度污染', type: 'warning', color: '#f0a33a' },
  { value: 4, label: '四级 · 中度污染', shortLabel: '中度污染', type: 'warning', color: '#e47f2d' },
  { value: 5, label: '五级 · 重度污染', shortLabel: '重度污染', type: 'danger', color: '#d94c3d' },
  { value: 6, label: '六级 · 严重污染', shortLabel: '严重污染', type: 'danger', color: '#9b1c31' }
]

export const FEEDBACK_STATUS = {
  0: { text: '待指派', type: 'info' },
  1: { text: '已指派', type: 'warning' },
  2: { text: '已完成', type: 'success' }
}

export function formatAqiLevel(level) {
  return AQI_LEVELS.find(item => item.value === Number(level)) || { value: level, label: `等级 ${level}`, shortLabel: `等级 ${level}`, type: 'info', color: '#64748b' }
}

export function formatFeedbackStatus(status) {
  return FEEDBACK_STATUS[Number(status)] || { text: '未知', type: 'info' }
}

export function formatExceed(value) {
  return value ? { text: '超标', type: 'danger' } : { text: '达标', type: 'success' }
}

export function formatDateTime(value) {
  if (!value) return '-'
  return String(value).replace('T', ' ').slice(0, 19)
}

export function normalizePage(page) {
  return {
    records: page?.records || [],
    total: Number(page?.total || 0),
    current: Number(page?.current || 1),
    size: Number(page?.size || 10)
  }
}
