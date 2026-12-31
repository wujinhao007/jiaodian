const { request } = require('../../utils/request')

Page({
  data: {
    username: '',
    password: '',
    errorText: '',
    loading: false
  },

  // 已登录用户直接进入首页。
  onLoad() {
    if (wx.getStorageSync('token')) {
      wx.switchTab({ url: '/pages/index/index' })
    }
  },

  onUsernameInput(event) {
    this.setData({ username: event.detail.value })
  },

  onPasswordInput(event) {
    this.setData({ password: event.detail.value })
  },

  // 登录：成功后保存 token 与用户信息，并切换到首页。
  async onLogin() {
    if (this.data.loading) {
      return
    }
    const username = this.data.username.trim()
    const password = this.data.password
    if (!username || !password) {
      this.setData({ errorText: '请输入用户名和密码' })
      return
    }

    this.setData({ loading: true, errorText: '' })
    try {
      const data = await request({
        url: '/auth/login',
        method: 'POST',
        data: { username, password }
      })
      wx.setStorageSync('token', data.token)
      wx.setStorageSync('user', data.user || {})
      wx.switchTab({ url: '/pages/index/index' })
    } catch (err) {
      this.setData({
        errorText: (err && err.message) || '登录失败，请再试一次',
        loading: false
      })
    }
  }
})
