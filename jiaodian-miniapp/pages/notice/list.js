const { request } = require('../../utils/request')
const { formatDate } = require('../../utils/date')

Page({
  data: {
    notices: [],
    loading: true
  },

  onLoad() {
    this.loadNotices()
  },

  async loadNotices() {
    try {
      const list = await request({ url: '/notifications' })
      const notices = (list || []).map((item) => {
        return Object.assign({}, item, { dateText: formatDate(item.createTime) })
      })
      this.setData({ notices, loading: false })
    } catch (err) {
      if (err && err.code === 401) {
        return
      }
      this.setData({ loading: false })
      wx.showToast({ title: (err && err.message) || '通知加载失败', icon: 'none' })
    }
  },

  // 与首页一致：先缓存当前通知，再跳转详情页。
  openNotice(event) {
    const notice = this.data.notices[event.currentTarget.dataset.index]
    if (!notice) {
      return
    }
    wx.setStorageSync('currentNotice', notice)
    wx.navigateTo({ url: '/pages/notice/detail' })
  }
})
