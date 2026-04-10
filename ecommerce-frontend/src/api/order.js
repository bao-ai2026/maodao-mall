import request from '@/utils/request'

/**
 * 创建订单
 */
export function createOrder(data) {
  return request({
    url: '/orders',
    method: 'post',
    data
  })
}

/**
 * 获取订单列表
 */
export function getOrderList(page = 1, size = 10, status = '') {
  return request({
    url: '/orders',
    method: 'get',
    params: { page, size, status }
  })
}

/**
 * 获取订单详情
 */
export function getOrderById(id) {
  return request({
    url: `/orders/${id}`,
    method: 'get'
  })
}

/**
 * 取消订单
 */
export function cancelOrder(id) {
  return request({
    url: `/orders/${id}/cancel`,
    method: 'put'
  })
}

/**
 * 支付订单
 */
export function payOrder(id, paymentMethod) {
  return request({
    url: `/orders/${id}/pay`,
    method: 'post',
    data: { paymentMethod }
  })
}
