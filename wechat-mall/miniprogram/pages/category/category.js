const api = require('../../utils/api')

Page({
  data: {
    categories: [],
    currentId: null,
    keyword: '',
    list: [],
    loading: false
  },

  onLoad(query) {
    this.keyword = query.keyword || ''
    this.presetCategoryId = query.categoryId ? Number(query.categoryId) : null
    this.load()
  },

  onShow() {
    if (this.loaded) {
      this.fetchProducts()
    }
  },

  load() {
    api.categories().then(categories => {
      const currentId = this.presetCategoryId || (categories[0] && categories[0].id)
      this.loaded = true
      this.setData({ categories, currentId, keyword: this.keyword || '' })
      this.fetchProducts()
    }).catch(err => wx.showToast({ title: err.message, icon: 'none' }))
  },

  fetchProducts() {
    this.setData({ loading: true })
    api.products({
      categoryId: this.data.keyword ? null : this.data.currentId,
      keyword: this.data.keyword,
      page: 0,
      size: 50
    }).then(page => {
      this.setData({ list: page.list || [], loading: false })
    }).catch(err => {
      this.setData({ loading: false })
      wx.showToast({ title: err.message, icon: 'none' })
    })
  },

  switchCat(e) {
    this.setData({ currentId: e.currentTarget.dataset.id, keyword: '' })
    this.fetchProducts()
  },

  goDetail(e) {
    wx.navigateTo({ url: '/pages/detail/detail?id=' + e.currentTarget.dataset.id })
  }
})
