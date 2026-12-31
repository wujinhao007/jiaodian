// 统一网络请求封装：自动拼接接口前缀、携带登录凭证，并统一处理成功、401 与网络异常。
const BASE_URL = 'http://140.143.165.115/api'

/**
 * 发起接口请求。
 * @param {Object} options 请求配置
 * @param {string} options.url 以 / 开头的接口路径，例如 /auth/login
 * @param {string} [options.method] 请求方法，默认 GET
 * @param {Object} [options.data] 请求参数
 * @returns {Promise<*>} 接口 data 字段；code 不为 200 或网络失败时 reject
 */
function request({ url, method = 'GET', data }) {
  return new Promise((resolve, reject) => {
    const token = wx.getStorageSync('token')
    const header = { 'Content-Type': 'application/json' }
    if (token) {
      header.Authorization = 'Bearer ' + token
    }

    wx.request({
      url: BASE_URL + url,
      method,
      data,
      header,
      success(res) {
        // 后端在令牌剩余有效期不足 15 天时会在响应头返回新令牌，这里直接替换本地旧令牌。
        const header = res.header || {}
        const refreshedToken = header['X-Refreshed-Token'] || header['x-refreshed-token']
        if (refreshedToken) {
          wx.setStorageSync('token', refreshedToken)
        }

        const body = res.data || {}
        if (body.code === 200) {
          resolve(body.data)
          return
        }

        // 已登录状态下凭证失效：清除本地信息并回到登录页；登录接口本身不触发跳转，便于展示错误提示。
        if ((res.statusCode === 401 || body.code === 401) && token) {
          wx.removeStorageSync('token')
          wx.removeStorageSync('user')
          wx.reLaunch({ url: '/pages/login/login' })
        }
        reject(body)
      },
      fail() {
        wx.showToast({ title: '网络不好，请再试一次', icon: 'none' })
        reject({ code: 0, message: '网络异常，请检查网络后重试' })
      }
    })
  })
}

module.exports = { request }
