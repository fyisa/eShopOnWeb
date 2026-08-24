const api = require('../../utils/api')

Page({
  data: { order: null },

  onLoad(query) {
    this.id = query.id
    this.load()
  },

  load() {
    api.order(this.id).then(order => this.setData({ order }))
      .catch(err => wx.showToast({ title: err.message, icon: 'none' }))
  },

  cancel() {
    api.cancelOrder(this.id).then(order => {
      this.setData({ order })
      wx.showToast({ title: '已取消', icon: 'success' })
    }).catch(err => wx.showToast({ title: err.message, icon: 'none' }))
  }
})
