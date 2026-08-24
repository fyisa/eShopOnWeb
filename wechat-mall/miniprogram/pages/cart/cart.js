const cart = require('../../utils/cart')
const { requireLogin } = require('../../utils/auth')

Page({
  data: {
    items: [],
    allSelected: true,
    totalAmount: 0,
    totalQuantity: 0
  },

  onShow() {
    this.refresh()
  },

  refresh() {
    const items = cart.readCart()
    const selected = items.filter(item => item.selected)
    const totalAmount = selected.reduce((sum, item) => sum + item.price * item.quantity, 0)
    const totalQuantity = selected.reduce((sum, item) => sum + item.quantity, 0)
    this.setData({
      items,
      allSelected: items.length > 0 && items.every(item => item.selected),
      totalAmount: totalAmount.toFixed(2),
      totalQuantity
    })
    getApp().updateCartBadge()
  },

  toggle(e) {
    cart.toggleSelect(e.currentTarget.dataset.id)
    this.refresh()
  },

  toggleAll() {
    cart.toggleAll(!this.data.allSelected)
    this.refresh()
  },

  plus(e) {
    const item = this.data.items.find(i => i.productId === e.currentTarget.dataset.id)
    cart.updateQuantity(item.productId, item.quantity + 1)
    this.refresh()
  },

  minus(e) {
    const item = this.data.items.find(i => i.productId === e.currentTarget.dataset.id)
    cart.updateQuantity(item.productId, item.quantity - 1)
    this.refresh()
  },

  checkout() {
    if (!this.data.totalQuantity) {
      wx.showToast({ title: '请选择商品', icon: 'none' })
      return
    }
    if (!requireLogin()) {
      return
    }
    wx.navigateTo({ url: '/pages/checkout/checkout' })
  }
})
