/**
 * 把后端返回的时间格式化为 YYYY-MM-DD，便于列表页大字展示。
 * @param {string|number|Date} value 后端时间值
 * @returns {string} 日期文本；无有效值时返回空字符串
 */
function formatDate(value) {
  if (!value) {
    return ''
  }
  // 统一按本地时区解析，避免直接截取 ISO 字符串导致凌晨记录差一天。
  const date = new Date(value)
  if (!Number.isNaN(date.getTime())) {
    const pad = (item) => (item < 10 ? '0' + item : '' + item)
    return date.getFullYear() + '-' + pad(date.getMonth() + 1) + '-' + pad(date.getDate())
  }
  if (typeof value === 'string' && value.length >= 10) {
    return value.slice(0, 10)
  }
  return ''
}

module.exports = { formatDate, formatDateCn }

/**
 * 把后端时间格式化为“2026年12月27日”的中文日期，供预定记录展示。
 * @param {string|number|Date} value 后端时间值
 * @returns {string} 中文日期文本；无有效值时返回空字符串
 */
function formatDateCn(value) {
  const text = formatDate(value)
  if (!text) {
    return ''
  }
  const parts = text.split('-')
  return parts[0] + '年' + Number(parts[1]) + '月' + Number(parts[2]) + '日'
}
