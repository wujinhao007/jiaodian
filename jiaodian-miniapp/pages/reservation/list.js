const { request } = require('../../utils/request')
const { toAbsoluteUrl } = require('../../utils/url')
const { formatDateCn } = require('../../utils/date')

// 后端状态码到页面大字标签的映射。
const STATUS_MAP = {
  PENDING: { text: '等合作社审核', className: 'status-pending' },
  APPROVED: { text: '已通过', className: 'status-approved' },
  REJECTED: { text: '没通过', className: 'status-rejected' }
}

Page({
  data: {
    loading: true,
    list: []
  },

  onShow() {
    this.loadMine()
  },

  // 拉取当前用户的预定记录；已有数据时静默刷新，避免页面闪烁。
  async loadMine() {
    if (this.data.list.length === 0) {
      this.setData({ loading: true })
    }
    try {
      const data = await request({ url: '/reservations/mine' })
      const list = (data || []).map((item) => {
        const status = STATUS_MAP[item.status] || { text: '未知状态', className: '' }
        return {
          id: item.id,
          productName: item.productName || '未知农资',
          imageUrl: toAbsoluteUrl(item.image),
          quantity: item.quantity,
          statusText: status.text,
          statusClass: status.className,
          reviewComment: item.reviewComment || '',
          dateText: formatDateCn(item.createTime)
        }
      })
      this.setData({ loading: false, list })
    } catch (err) {
      if (err && err.code === 401) {
        return
      }
      this.setData({ loading: false })
      wx.showToast({ title: (err && err.message) || '预定记录加载失败', icon: 'none' })
    }
  },

  onImageError(event) {
    const index = event.currentTarget.dataset.index
    this.setData({ ['list[' + index + '].imageUrl']: '' })
  },

  goProduct() {
    wx.switchTab({ url: '/pages/product/list' })
  }
})
