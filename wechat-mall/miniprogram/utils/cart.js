const CART_KEY = 'mall_cart'

function readCart() {
  return wx.getStorageSync(CART_KEY) || []
}

function writeCart(items) {
  wx.setStorageSync(CART_KEY, items)
  const app = getApp()
  if (app && app.updateCartBadge) {
    app.updateCartBadge()
  }
}

function cartCount() {
  return readCart().reduce((sum, item) => sum + item.quantity, 0)
}

function addToCart(product, quantity) {
  const qty = quantity || 1
  const items = readCart()
  const found = items.find(item => item.productId === product.id)
  if (found) {
    found.quantity += qty
  } else {
    items.push({
      productId: product.id,
      name: product.name,
      pictureUri: product.pictureUri,
      price: product.price,
      quantity: qty,
      selected: true
    })
  }
  writeCart(items)
  return items
}

function updateQuantity(productId, quantity) {
  let items = readCart()
  if (quantity <= 0) {
    items = items.filter(item => item.productId !== productId)
  } else {
    items.forEach(item => {
      if (item.productId === productId) {
        item.quantity = quantity
      }
    })
  }
  writeCart(items)
  return items
}

function toggleSelect(productId) {
  const items = readCart()
  items.forEach(item => {
    if (item.productId === productId) {
      item.selected = !item.selected
    }
  })
  writeCart(items)
  return items
}

function toggleAll(selected) {
  const items = readCart()
  items.forEach(item => {
    item.selected = selected
  })
  writeCart(items)
  return items
}

function selectedItems() {
  return readCart().filter(item => item.selected)
}

function removeSelected() {
  const items = readCart().filter(item => !item.selected)
  writeCart(items)
  return items
}

function clearByProductIds(ids) {
  const items = readCart().filter(item => ids.indexOf(item.productId) === -1)
  writeCart(items)
  return items
}

module.exports = {
  readCart,
  writeCart,
  cartCount,
  addToCart,
  updateQuantity,
  toggleSelect,
  toggleAll,
  selectedItems,
  removeSelected,
  clearByProductIds
}
