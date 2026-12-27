/** 个人资料字段，提交农资预定或农具租借前必须填写完整。 */
export const PROFILE_FIELDS = ['name', 'phone', 'address']

/**
 * 读取本地保存的登录用户信息。
 * @returns 解析失败时返回空对象。
 */
export function readStoredUser() {
  try {
    const user = JSON.parse(localStorage.getItem('user') || '{}')
    return user && typeof user === 'object' ? user : {}
  } catch {
    return {}
  }
}

/**
 * 判断用户是否已填写完整的姓名、电话和地址。
 * @param {object} user 待判断的用户对象，默认取本地登录用户。
 * @returns 三个字段都不为空时返回 true。
 */
export function isProfileComplete(user = readStoredUser()) {
  return PROFILE_FIELDS.every((field) => String(user[field] || '').trim() !== '')
}

/**
 * 生成带返回地址的个人资料编辑链接。
 * @param {string} currentPath 用户当前所在页面路径。
 * @returns 形如 /profile?edit=1&redirect=... 的地址。
 */
export function profileEditPath(currentPath) {
  return `/profile?edit=1&redirect=${encodeURIComponent(currentPath)}`
}
