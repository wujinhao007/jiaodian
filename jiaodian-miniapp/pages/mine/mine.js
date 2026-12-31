Page({
  data: {
    name: '',
    phone: '',
    address: ''
  },

  // 资料直接读取本地缓存的用户对象，避免普通农户访问用户管理接口被拒。
  onShow() {
    const user = wx.getStorageSync('user') || {}
    this.setData({
      name: user.name || '',
      phone: user.phone || '',
      address: user.address || ''
    })
  },

  goEdit() {
    wx.navigateTo({ url: '/pages/mine/edit' })
  },

  onLogout() {
    wx.showModal({
      title: '退出登录',
      content: '确定要退出当前账号吗？',
      success: (res) => {
        if (!res.confirm) {
          return
        }
        wx.removeStorageSync('token')
        wx.removeStorageSync('user')
        wx.reLaunch({ url: '/pages/login/login' })
      }
    })
  }
})
