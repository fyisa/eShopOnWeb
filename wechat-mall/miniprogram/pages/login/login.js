const api = require('../../utils/api')
const { setSession } = require('../../utils/auth')

Page({
  data: {
    username: '13800138000',
    password: '123456',
    loading: false
  },

  onUsername(e) { this.setData({ username: e.detail.value }) },
  onPassword(e) { this.setData({ password: e.detail.value }) },

  submit() {
    if (this.data.loading) return
    this.setData({ loading: true })
    api.login(this.data.username, this.data.password)
      .then(res => {
        setSession(res.token, res.user)
        wx.showToast({ title: '登录成功', icon: 'success' })
        setTimeout(() => wx.navigateBack(), 400)
      })
      .catch(err => {
        this.setData({ loading: false })
        wx.showToast({ title: err.message, icon: 'none' })
      })
  }
})
