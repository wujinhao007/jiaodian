const { request } = require('../../utils/request')
const { formatDate } = require('../../utils/date')

Page({
  data: {
    greeting: '您好',
    notices: []
  },

  onShow() {
    const token = wx.getStorageSync('token')
    if (!token) {
      wx.reLaunch({ url: '/pages/login/login' })
      return
    }
    const user = wx.getStorageSync('user') || {}
    this.setData({
      greeting: '您好，' + (user.name || user.username || '农户')
    })
    this.loadNotices()
  },

  // 拉取通知并只保留最新 3 条，供首页快速浏览。
  async loadNotices() {
    try {
      const list = await request({ url: '/notifications' })
      const notices = (list || []).slice(0, 3).map((item) => {
        return Object.assign({}, item, { dateText: formatDate(item.createTime) })
      })
      this.setData({ notices })
    } catch (err) {
      if (err && err.code === 401) {
        return
      }
      wx.showToast({ title: (err && err.message) || '通知加载失败', icon: 'none' })
    }
  },

  goProduct() {
    wx.switchTab({ url: '/pages/product/list' })
  },

  goReservation() {
    wx.switchTab({ url: '/pages/reservation/list' })
  },

  goNoticeList() {
    wx.navigateTo({ url: '/pages/notice/list' })
  },

  goLedger() {
    wx.navigateTo({ url: '/pages/ledger/ledger' })
  },

  // 点击通知时先缓存当前这条，详情页直接读取，避免重复请求。
  openNotice(event) {
    const notice = this.data.notices[event.currentTarget.dataset.index]
    if (!notice) {
      return
    }
    wx.setStorageSync('currentNotice', notice)
    wx.navigateTo({ url: '/pages/notice/detail' })
  }
})
