const { request } = require('../../utils/request')
const { toAbsoluteUrl } = require('../../utils/url')

Page({
  data: {
    loading: true,
    product: null
  },

  onLoad(options) {
    this.productId = options.id
    this.loaded = false
    this.loadProduct(false)
  },

  // 从预定页返回时静默刷新库存与状态，不显示加载占位。
  onShow() {
    if (this.loaded) {
      this.loadProduct(true)
    }
  },

  async loadProduct(silent) {
    if (!silent) {
      this.setData({ loading: true })
    }
    try {
      const data = await request({ url: '/products/' + this.productId })
      const unit = data.unit || '份'
      const stock = Number(data.stock) || 0
      this.loaded = true
      this.setData({
        loading: false,
        product: {
          id: data.id,
          name: data.name || '未命名农资',
          imageUrl: toAbsoluteUrl(data.image),
          priceText: '¥' + (Number(data.price) || 0).toFixed(2) + ' / ' + unit,
          stockText: stock > 0 ? '还剩' + stock + unit : '已卖完',
          soldOut: stock <= 0,
          description: data.description || ''
        }
      })
    } catch (err) {
      if (err && err.code === 401) {
        return
      }
      if (!silent) {
        this.setData({ loading: false })
      }
      wx.showToast({ title: (err && err.message) || '商品加载失败', icon: 'none' })
    }
  },

  goReserve() {
    const product = this.data.product
    if (!product || product.soldOut) {
      return
    }
    wx.navigateTo({ url: '/pages/product/reserve?id=' + product.id })
  }
})
