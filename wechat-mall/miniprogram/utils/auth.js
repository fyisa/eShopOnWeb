const TOKEN_KEY = 'mall_token'
const USER_KEY = 'mall_user'

function getToken() {
  return wx.getStorageSync(TOKEN_KEY) || ''
}

function getUser() {
  return wx.getStorageSync(USER_KEY) || null
}

function setSession(token, user) {
  wx.setStorageSync(TOKEN_KEY, token)
  wx.setStorageSync(USER_KEY, user)
}

function clearSession() {
  wx.removeStorageSync(TOKEN_KEY)
  wx.removeStorageSync(USER_KEY)
}

function requireLogin() {
  if (getToken()) {
    return true
  }
  wx.navigateTo({ url: '/pages/login/login' })
  return false
}

module.exports = {
  getToken,
  getUser,
  setSession,
  clearSession,
  requireLogin
}
