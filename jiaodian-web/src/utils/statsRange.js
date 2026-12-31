/**
 * 数据统计页面共用的时间范围工具，统一输出 yyyy-MM-dd 字符串供后端解析。
 */

/**
 * 生成本地日期字符串。
 * @param {Date} date 日期对象
 * @returns {string} yyyy-MM-dd
 */
export function formatDateOnly(date) {
  const pad = (value) => String(value).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
}

export const quickRanges = [
  { key: 'today', label: '今日' },
  { key: 'week', label: '本周' },
  { key: 'month', label: '本月' },
  { key: 'year', label: '本年' }
]

/**
 * 按快捷选项计算时间范围。
 *
 * @param {string} key today/week/month/year
 * @param {Date} now 基准时间
 * @returns {{start: string, end: string}} 起止日期
 */
export function rangeOf(key, now = new Date()) {
  const end = formatDateOnly(now)
  if (key === 'today') {
    return { start: end, end }
  }
  if (key === 'week') {
    const start = new Date(now)
    const weekday = (now.getDay() + 6) % 7
    start.setDate(now.getDate() - weekday)
    return { start: formatDateOnly(start), end }
  }
  if (key === 'month') {
    const start = new Date(now.getFullYear(), now.getMonth(), 1)
    return { start: formatDateOnly(start), end }
  }
  const start = new Date(now.getFullYear(), 0, 1)
  return { start: formatDateOnly(start), end }
}

/**
 * 金额千分位展示，保留两位小数。
 * @param {number|string|null|undefined} value 金额
 * @returns {string} 形如 1,234.00
 */
export function moneyText(value) {
  return Number(value || 0).toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  })
}
