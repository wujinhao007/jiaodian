const { request } = require('../../utils/request')

Page({
  data: {
    name: '',
    phone: '',
    address: '',
    errorText: '',
    saving: false
  },

  onLoad() {
    const user = wx.getStorageSync('user') || {}
    this.setData({
      name: user.name || '',
      phone: user.phone || '',
      address: user.address || ''
    })
  },

  onNameInput(event) {
    this.setData({ name: event.detail.value })
  },

  onPhoneInput(event) {
    this.setData({ phone: event.detail.value })
  },

  onAddressInput(event) {
    this.setData({ address: event.detail.value })
  },

  // 保存资料：成功后把后端返回的用户对象写回本地缓存并返回“我的”页。
  async onSave() {
    if (this.data.saving) {
      return
    }
    this.setData({ saving: true, errorText: '' })
    try {
      const user = await request({
        url: '/users/me',
        method: 'PUT',
        data: {
          name: this.data.name.trim(),
          phone: this.data.phone.trim(),
          address: this.data.address.trim()
        }
      })
      wx.setStorageSync('user', user || {})
      wx.showToast({ title: '已保存', icon: 'success' })
      wx.navigateBack()
    } catch (err) {
      this.setData({
        errorText: (err && err.message) || '保存失败，请再试一次',
        saving: false
      })
    }
  }
})
