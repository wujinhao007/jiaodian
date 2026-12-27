/**
 * 把后端返回的时间（ISO 字符串、时间戳或 Date）格式化为本地时间文本。
 * @param {string|number|Date|null|undefined} value 后端时间值
 * @returns {string} 形如 2026-12-27 09:30 的本地时间；无有效值时返回占位符
 */
export function formatDateTime(value) {
  if (!value) return '—'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return String(value)
  const pad = (item) => String(item).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}`
}
