import request from '../request.js'

// 由《概要设计说明书》3.3 接口清单生成，共 9 个接口

/** 加入购物车接口 —— POST /api/cart */
export function cart(data) {
  return request({ url: '/cart', method: 'post', data })
}

/** 创建订单接口 —— POST /api/orders */
export function orders(data) {
  return request({ url: '/orders', method: 'post', data })
}

/** 模拟支付接口 —— POST /api/orders/{id}/pay */
export function pay(id, data) {
  return request({ url: `/orders/${id}/pay`, method: 'post', data })
}

/** 订单查询接口 —— GET /api/orders */
export function listOrders(params) {
  return request({ url: '/orders', method: 'get', params })
}

/** 订单取消接口 —— PUT /api/orders/{id}/cancel */
export function updateOrdersCancel(id, data) {
  return request({ url: `/orders/${id}/cancel`, method: 'put', data })
}

/** 接单/拒单接口 —— PUT /api/orders/{id}/accept */
export function updateOrdersAccept(id, data) {
  return request({ url: `/orders/${id}/accept`, method: 'put', data })
}

/** 发货录入接口 —— PUT /api/orders/{id}/ship */
export function updateOrdersShip(id, data) {
  return request({ url: `/orders/${id}/ship`, method: 'put', data })
}

/** 确认收货接口 —— PUT /api/orders/{id}/confirm */
export function updateOrdersConfirm(id, data) {
  return request({ url: `/orders/${id}/confirm`, method: 'put', data })
}

/** 订单统计接口 —— GET /api/orders/stats */
export function listOrdersStats(params) {
  return request({ url: '/orders/stats', method: 'get', params })
}

/** 购物车列表 —— GET /api/cart */
export function listCart(params) {
  return request({ url: '/cart', method: 'get', params })
}
/** 删除购物车条目 —— DELETE /api/cart/{id} */
export function deleteCart(id) {
  return request({ url: `/cart/${id}`, method: 'delete' })
}

/** 修改购物车数量 —— PUT /api/cart/{id} */
export function updateCart(id, data) {
  return request({ url: `/cart/${id}`, method: 'put', data })
}
