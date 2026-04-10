import request from '@/utils/request'

/**
 * 获取购物车
 */
export function getCart() {
  return request({
    url: '/cart',
    method: 'get'
  })
}

/**
 * 添加商品到购物车
 */
export function addToCart(productId, quantity) {
  return request({
    url: '/cart/items',
    method: 'post',
    data: { productId, quantity }
  })
}

/**
 * 更新购物车商品数量
 */
export function updateCartItem(productId, quantity) {
  return request({
    url: `/cart/items/${productId}`,
    method: 'put',
    params: { quantity }
  })
}

/**
 * 删除购物车商品
 */
export function removeFromCart(productId) {
  return request({
    url: `/cart/items/${productId}`,
    method: 'delete'
  })
}

/**
 * 清空购物车
 */
export function clearCart() {
  return request({
    url: '/cart',
    method: 'delete'
  })
}
