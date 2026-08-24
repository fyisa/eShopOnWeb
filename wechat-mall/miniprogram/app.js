const { getToken } = require('./utils/auth')
const { cartCount } = require('./utils/cart')

App({
  globalData: {
    apiBase: 'http://127.0.0.1:8080/api'
  },

  onLaunch() {
    this.updateCartBadge()
  },

  updateCartBadge() {
    const count = cartCount()
    if (count > 0) {
      wx.setTabBarBadge({ index: 2, text: String(count) })
    } else {
      wx.removeTabBarBadge({ index: 2 })
    }
  },

  isLoggedIn() {
    return !!getToken()
  }
})
