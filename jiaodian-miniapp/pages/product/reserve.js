const { request } = require('../../utils/request')

Page({
  data: {
    loading: true,
    product: null,
    quantity: 1,
    totalText: '¥0.00',
    errorText: '',
    submitting: false,
    soldOut: false
  },

  onLoad(options) {
    this.productId = options.id
    this.loadProduct()
  },

  async loadProduct() {
    try {
      const data = await request({ url: '/products/' + this.productId })
      const unit = data.unit || '份'
      const stock = Number(data.stock) || 0
      this.price = Number(data.price) || 0
      this.stock = stock
      this.setData({
        loading: false,
        soldOut: stock <= 0,
        product: {
          id: data.id,
          name: data.name || '未命名农资',
          priceText: '¥' + this.price.toFixed(2) + ' / ' + unit,
          stockText: '库存 ' + stock + unit,
          stock
        }
      })
      this.updateQuantity(1)
    } catch (err) {
      if (err && err.code === 401) {
        return
      }
      this.setData({ loading: false })
      wx.showToast({ title: (err && err.message) || '商品加载失败', icon: 'none' })
    }
  },

  updateQuantity(quantity) {
    this.setData({
      quantity,
      totalText: '¥' + ((this.price || 0) * quantity).toFixed(2)
    })
  },

  decrease() {
    if (this.data.quantity <= 1) {
      return
    }
    this.updateQuantity(this.data.quantity - 1)
  },

  increase() {
    if (this.data.quantity >= this.stock) {
      return
    }
    this.updateQuantity(this.data.quantity + 1)
  },

  // 提交预定：成功后提示等待审核，并回到首页。
  async onSubmit() {
    if (this.data.submitting || this.data.soldOut) {
      return
    }
    this.setData({ submitting: true, errorText: '' })
    try {
      await request({
        url: '/reservations',
        method: 'POST',
        data: { productId: Number(this.productId), quantity: this.data.quantity }
      })
      wx.showModal({
        title: '提交成功',
        content: "请等合作社审核，审核结果在'我的预定'里看",
        showCancel: false,
        success: () => {
          wx.switchTab({ url: '/pages/index/index' })
        }
      })
    } catch (err) {
      this.setData({
        errorText: (err && err.message) || '提交失败，请再试一次',
        submitting: false
      })
    }
  }
})
