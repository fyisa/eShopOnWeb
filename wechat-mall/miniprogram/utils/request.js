const { apiBase } = require('./config')
const { getToken, clearSession } = require('./auth')

function request(options) {
  const token = getToken()
  const header = Object.assign({ 'Content-Type': 'application/json' }, options.header || {})
  if (token) {
    header.Authorization = 'Bearer ' + token
  }
  return new Promise((resolve, reject) => {
    wx.request({
      url: apiBase + options.url,
      method: options.method || 'GET',
      data: options.data,
      header,
      success(res) {
        const body = res.data || {}
        if (res.statusCode === 401) {
          clearSession()
          reject(new Error(body.message || '请先登录'))
          return
        }
        if (res.statusCode >= 400 || (body.code && body.code !== 0)) {
          reject(new Error(body.message || '请求失败'))
          return
        }
        resolve(body.data)
      },
      fail() {
        reject(new Error('无法连接商城服务，请确认 Spring Boot 已启动'))
      }
    })
  })
}

module.exports = { request }
