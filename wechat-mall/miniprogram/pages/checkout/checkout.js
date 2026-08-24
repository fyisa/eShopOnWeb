const api = require('../../utils/api')
const cart = require('../../utils/cart')

Page({
  data: {
    items: [],
    totalAmount: '0.00',
    receiver: '张三',
    phone: '13800138000',
    address: '北京市海淀区中关村大街 1 号 eShop 园区',
    submitting: false
  },

  onLoad() {
    const items = cart.selectedItems()
    if (!items.length) {
      wx.showToast({ title: '没有待结算商品', icon: 'none' })
      setTimeout(() => wx.navigateBack(), 400)
      return
    }
    const totalAmount = items.reduce((sum, item) => sum + item.price * item.quantity, 0)
    this.setData({ items, totalAmount: totalAmount.toFixed(2) })
    api.addresses().then(list => {
      if (list && list[0]) {
        this.setData({
          receiver: list[0].receiver,
          phone: list[0].phone,
          address: list[0].fullAddress
        })
      }
    }).catch(() => {})
  },

  onReceiver(e) { this.setData({ receiver: e.detail.value }) },
  onPhone(e) { this.setData({ phone: e.detail.value }) },
  onAddress(e) { this.setData({ address: e.detail.value }) },

  submit() {
    if (this.data.submitting) return
    if (!this.data.receiver || !this.data.phone || !this.data.address) {
      wx.showToast({ title: '请完善收货信息', icon: 'none' })
      return
    }
    this.setData({ submitting: true })
    api.createOrder({
      items: this.data.items.map(item => ({ productId: item.productId, quantity: item.quantity })),
      receiver: this.data.receiver,
      phone: this.data.phone,
      address: this.data.address
    }).then(order => {
      cart.clearByProductIds(this.data.items.map(item => item.productId))
      wx.redirectTo({ url: '/pages/order-detail/order-detail?id=' + order.id })
    }).catch(err => {
      this.setData({ submitting: false })
      wx.showToast({ title: err.message, icon: 'none' })
    })
  }
})
