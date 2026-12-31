// 把后端返回的相对地址补全为可直接访问的完整地址。
const ORIGIN = 'http://140.143.165.115'

/**
 * 补全图片等资源地址。
 * @param {string} url 后端返回的地址，可能是 http 开头、/ 开头或纯路径
 * @returns {string} 可直接访问的完整地址；空值返回空字符串
 */
function toAbsoluteUrl(url) {
  if (!url) {
    return ''
  }
  const text = String(url).trim()
  if (!text) {
    return ''
  }
  if (/^https?:\/\//i.test(text)) {
    return text
  }
  if (text.charAt(0) === '/') {
    return ORIGIN + text
  }
  return ORIGIN + '/' + text
}

module.exports = { toAbsoluteUrl }
