const { request } = require('./request')

function health() {
  return request({ url: '/health' })
}

function home() {
  return request({ url: '/home' })
}

function categories() {
  return request({ url: '/categories' })
}

function products(params) {
  return request({ url: '/products', data: params })
}

function product(id) {
  return request({ url: '/products/' + id })
}

function login(username, password) {
  return request({ url: '/auth/login', method: 'POST', data: { username, password } })
}

function register(payload) {
  return request({ url: '/auth/register', method: 'POST', data: payload })
}

function profile() {
  return request({ url: '/auth/me' })
}

function addresses() {
  return request({ url: '/addresses' })
}

function createOrder(payload) {
  return request({ url: '/orders', method: 'POST', data: payload })
}

function orders(status) {
  return request({ url: '/orders', data: status ? { status } : {} })
}

function order(id) {
  return request({ url: '/orders/' + id })
}

function cancelOrder(id) {
  return request({ url: '/orders/' + id + '/cancel', method: 'POST' })
}

module.exports = {
  health,
  home,
  categories,
  products,
  product,
  login,
  register,
  profile,
  addresses,
  createOrder,
  orders,
  order,
  cancelOrder
}
