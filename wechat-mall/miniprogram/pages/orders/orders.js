const api = require('../../utils/api')

Page({
  data: { list: [], status: '' },

  onShow() {
    this.load()
  },

  load() {
    api.orders(this.data.status || null).then(list => {
      this.setData({ list: list || [] })
    }).catch(err => wx.showToast({ title: err.message, icon: 'none' }))
  },

  filter(e) {
    this.setData({ status: e.currentTarget.dataset.status })
    this.load()
  },

  goDetail(e) {
    wx.navigateTo({ url: '/pages/order-detail/order-detail?id=' + e.currentTarget.dataset.id })
  }
})
