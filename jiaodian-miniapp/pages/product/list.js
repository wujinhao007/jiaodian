const { request } = require('../../utils/request')
const { toAbsoluteUrl } = require('../../utils/url')

Page({
  data: {
    loading: true,
    categories: ['全部'],
    activeCategory: '全部',
    list: []
  },

  onLoad() {
    this.allProducts = []
  },

  // 每次回到农资页都刷新库存，保留用户当前选中的分类。
  onShow() {
    this.loadProducts()
  },

  // 拉取农资列表，并整理出分类标签、价格与库存展示文案。
  async loadProducts() {
    if (!this.loadedOnce && this.data.list.length === 0) {
      this.setData({ loading: true })
    }
    try {
      const data = await request({ url: '/products' })
      this.allProducts = (data || []).map((item) => this.formatProduct(item))

      const categories = ['全部']
      this.allProducts.forEach((item) => {
        if (item.category && categories.indexOf(item.category) === -1) {
          categories.push(item.category)
        }
      })

      this.loadedOnce = true
      this.setData({ loading: false, categories })
      this.applyFilter(this.data.activeCategory)
    } catch (err) {
      if (err && err.code === 401) {
        return
      }
      this.setData({ loading: false })
      wx.showToast({ title: (err && err.message) || '农资加载失败', icon: 'none' })
    }
  },

  formatProduct(item) {
    const unit = item.unit || '份'
    const stock = Number(item.stock) || 0
    const price = Number(item.price) || 0
    return {
      id: item.id,
      name: item.name || '未命名农资',
      category: item.category || '',
      imageUrl: toAbsoluteUrl(item.image),
      priceText: '¥' + price.toFixed(2) + ' / ' + unit,
      stockText: stock > 0 ? '还剩' + stock + unit : '已卖完',
      soldOut: stock <= 0
    }
  },

  applyFilter(category) {
    const list = category === '全部'
      ? this.allProducts
      : this.allProducts.filter((item) => item.category === category)
    this.setData({ activeCategory: category, list })
  },

  onCategoryTap(event) {
    const category = event.currentTarget.dataset.category
    if (category === this.data.activeCategory) {
      return
    }
    this.applyFilter(category)
  },

  // 图片加载失败时替换为占位表情，避免出现破图。
  onImageError(event) {
    const index = event.currentTarget.dataset.index
    this.setData({ ['list[' + index + '].imageUrl']: '' })
  },

  goDetail(event) {
    const id = event.currentTarget.dataset.id
    wx.navigateTo({ url: '/pages/product/detail?id=' + id })
  }
})
