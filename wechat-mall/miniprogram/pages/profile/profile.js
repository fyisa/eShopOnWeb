const { getUser, clearSession, requireLogin } = require('../../utils/auth')

Page({
  data: { user: null },

  onShow() {
    this.setData({ user: getUser() })
  },

  login() {
    wx.navigateTo({ url: '/pages/login/login' })
  },

  orders() {
    if (requireLogin()) {
      wx.navigateTo({ url: '/pages/orders/orders' })
    }
  },

  logout() {
    clearSession()
    this.setData({ user: null })
    wx.showToast({ title: '已退出', icon: 'success' })
  }
})
