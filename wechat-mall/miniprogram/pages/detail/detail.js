const api = require('../../utils/api')
const cart = require('../../utils/cart')
const { requireLogin } = require('../../utils/auth')

Page({
  data: {
    product: null,
    quantity: 1
  },

  onLoad(query) {
    this.id = query.id
    api.product(query.id).then(product => {
      this.setData({ product })
      wx.setNavigationBarTitle({ title: product.name })
    }).catch(err => wx.showToast({ title: err.message, icon: 'none' }))
  },

  plus() {
    const max = this.data.product.stock
    this.setData({ quantity: Math.min(max, this.data.quantity + 1) })
  },

  minus() {
    this.setData({ quantity: Math.max(1, this.data.quantity - 1) })
  },

  addCart() {
    cart.addToCart(this.data.product, this.data.quantity)
    wx.showToast({ title: '已加入购物车', icon: 'success' })
  },

  buyNow() {
    cart.addToCart(this.data.product, this.data.quantity)
    const items = cart.readCart().map(item => Object.assign({}, item, {
      selected: item.productId === this.data.product.id
    }))
    cart.writeCart(items)
    if (!requireLogin()) {
      return
    }
    wx.navigateTo({ url: '/pages/checkout/checkout' })
  }
})
