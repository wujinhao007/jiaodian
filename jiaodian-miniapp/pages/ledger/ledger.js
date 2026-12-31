const { request } = require('../../utils/request')
const { formatDateCn } = require('../../utils/date')

// 预定、租借记录的状态文案。
const STATUS_TEXT = {
  PENDING: '等合作社审核',
  APPROVED: '已通过',
  REJECTED: '没通过'
}

Page({
  data: {
    loading: true,
    totalIncome: '0.00',
    totalExpense: '0.00',
    entries: []
  },

  onShow() {
    this.loadLedger()
  },

  // 拉取账单：收支合计由后端算好，这里只做展示格式化。
  async loadLedger() {
    if (this.data.entries.length === 0) {
      this.setData({ loading: true })
    }
    try {
      const data = await request({ url: '/ledger' })
      const entries = (data.entries || []).map((item) => {
        const isPurchase = item.source === 'PURCHASE'
        const unit = item.unit || ''
        return {
          entryKey: item.entryKey,
          id: isPurchase ? String(item.entryKey).replace('purchase-', '') : '',
          isPurchase,
          title: item.title || '未命名',
          quantityText: 'x' + item.quantity + (unit ? ' ' + unit : ''),
          dateText: formatDateCn(item.time),
          amountText: (isPurchase ? '+¥' : '−¥') + (Number(item.amount) || 0).toFixed(2),
          statusText: isPurchase ? '' : (STATUS_TEXT[item.status] || ''),
          statusClass: isPurchase ? '' : 'status-' + String(item.status || '').toLowerCase(),
          note: item.note || ''
        }
      })
      this.setData({
        loading: false,
        totalIncome: (Number(data.totalIncome) || 0).toFixed(2),
        totalExpense: (Number(data.totalExpense) || 0).toFixed(2),
        entries
      })
    } catch (err) {
      if (err && err.code === 401) {
        return
      }
      this.setData({ loading: false })
      wx.showToast({ title: (err && err.message) || '账单加载失败', icon: 'none' })
    }
  },

  goAdd() {
    wx.navigateTo({ url: '/pages/ledger/add' })
  },

  onDelete(event) {
    const id = event.currentTarget.dataset.id
    if (!id) {
      return
    }
    wx.showModal({
      title: '删除这笔收入？',
      content: '删除后不能恢复',
      success: (res) => {
        if (res.confirm) {
          this.doDelete(id)
        }
      }
    })
  },

  async doDelete(id) {
    try {
      await request({ url: '/ledger/incomes/' + id, method: 'DELETE' })
      this.loadLedger()
    } catch (err) {
      if (err && err.code === 401) {
        return
      }
      wx.showToast({ title: (err && err.message) || '删除失败', icon: 'none' })
    }
  }
})
