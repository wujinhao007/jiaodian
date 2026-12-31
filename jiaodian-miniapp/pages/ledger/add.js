const { request } = require('../../utils/request')

// 数量、金额只接受最多两位小数的正数。
const NUMBER_RE = /^\d+(\.\d{1,2})?$/

function todayString() {
  const now = new Date()
  const pad = (item) => (item < 10 ? '0' + item : '' + item)
  return now.getFullYear() + '-' + pad(now.getMonth() + 1) + '-' + pad(now.getDate())
}

function toDisplayDate(dateText) {
  const parts = String(dateText).split('-')
  if (parts.length !== 3) {
    return dateText
  }
  return parts[0] + '年' + Number(parts[1]) + '月' + Number(parts[2]) + '日'
}

Page({
  data: {
    cropName: '',
    quantity: '',
    unit: '千克',
    amount: '',
    purchaseDate: '',
    dateDisplay: '',
    remark: '',
    errorText: '',
    saving: false
  },

  onLoad() {
    const today = todayString()
    this.setData({ purchaseDate: today, dateDisplay: toDisplayDate(today) })
  },

  onNameInput(event) {
    this.setData({ cropName: event.detail.value })
  },

  onQuantityInput(event) {
    this.setData({ quantity: event.detail.value })
  },

  onUnitInput(event) {
    this.setData({ unit: event.detail.value })
  },

  onAmountInput(event) {
    this.setData({ amount: event.detail.value })
  },

  onRemarkInput(event) {
    this.setData({ remark: event.detail.value })
  },

  onDateChange(event) {
    const date = event.detail.value
    this.setData({ purchaseDate: date, dateDisplay: toDisplayDate(date) })
  },

  validate() {
    if (!this.data.cropName.trim()) {
      return '请填写卖的是什么'
    }
    if (!NUMBER_RE.test(this.data.quantity.trim()) || Number(this.data.quantity) <= 0) {
      return '卖了多少要填大于0的数字，最多两位小数'
    }
    if (!NUMBER_RE.test(this.data.amount.trim()) || Number(this.data.amount) <= 0) {
      return '卖了多少钱要填大于0的数字，最多两位小数'
    }
    return ''
  },

  // 保存收购收入：校验通过后按后端约定格式提交，成功返回记账本。
  async onSave() {
    if (this.data.saving) {
      return
    }
    const message = this.validate()
    if (message) {
      this.setData({ errorText: message })
      return
    }

    const payload = {
      cropName: this.data.cropName.trim(),
      quantity: Number(this.data.quantity),
      amount: Number(this.data.amount),
      purchaseTime: this.data.purchaseDate + 'T00:00:00'
    }
    const unit = this.data.unit.trim()
    if (unit) {
      payload.unit = unit
    }
    const remark = this.data.remark.trim()
    if (remark) {
      payload.remark = remark
    }

    this.setData({ saving: true, errorText: '' })
    try {
      await request({ url: '/ledger/incomes', method: 'POST', data: payload })
      wx.showToast({ title: '已记账', icon: 'success' })
      wx.navigateBack()
    } catch (err) {
      this.setData({
        errorText: (err && err.message) || '保存失败，请再试一次',
        saving: false
      })
    }
  }
})
