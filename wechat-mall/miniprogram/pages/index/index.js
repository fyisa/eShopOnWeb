const api = require('../../utils/api')
const cart = require('../../utils/cart')

Page({
  data: {
    banners: [],
    categories: [],
    hotProducts: [],
    newProducts: [],
    keyword: '',
    loading: true,
    error: ''
  },

  onShow() {
    this.loadHome()
  },

  loadHome() {
    this.setData({ loading: true, error: '' })
    Promise.all([api.home(), api.categories()])
      .then(([home, categories]) => {
        this.setData({
          banners: home.banners || [],
          hotProducts: home.hotProducts || [],
          newProducts: home.newProducts || [],
          categories: categories || [],
          loading: false
        })
      })
      .catch(err => {
        this.setData({ loading: false, error: err.message })
      })
  },

  onKeyword(e) {
    this.setData({ keyword: e.detail.value })
  },

  onSearch() {
    const keyword = this.data.keyword.trim()
    wx.navigateTo({
      url: '/pages/category/category?keyword=' + encodeURIComponent(keyword)
    })
  },

  goBanner(e) {
    const id = e.currentTarget.dataset.id
    if (id) {
      wx.navigateTo({ url: '/pages/detail/detail?id=' + id })
    }
  },

  goCategory(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: '/pages/category/category?categoryId=' + id })
  },

  goDetail(e) {
    wx.navigateTo({ url: '/pages/detail/detail?id=' + e.currentTarget.dataset.id })
  },

  addCart(e) {
    const product = e.currentTarget.dataset.product
    cart.addToCart(product, 1)
    wx.showToast({ title: '已加入购物车', icon: 'success' })
  }
})
