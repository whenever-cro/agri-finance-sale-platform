import request from '../request.js'

// 由《概要设计说明书》3.3 接口清单生成，共 6 个接口

/** 商品发布接口 —— POST /api/goods */
export function goods(data) {
  return request({ url: '/goods', method: 'post', data })
}

/** 商品编辑接口 —— PUT /api/goods/{id} */
export function updateGoods(id, data) {
  return request({ url: `/goods/${id}`, method: 'put', data })
}

/** 商品上下架接口 —— PUT /api/goods/{id}/status */
export function updateGoodsStatus(id, data) {
  return request({ url: `/goods/${id}/status`, method: 'put', data })
}

/** 商品列表接口 —— GET /api/goods */
export function listGoods(params) {
  return request({ url: '/goods', method: 'get', params })
}

/** 商品搜索接口 —— GET /api/goods/search */
export function listGoodsSearch(params) {
  return request({ url: '/goods/search', method: 'get', params })
}

/** 商品详情接口 —— GET /api/goods/{id} */
export function getGoods(id, params) {
  return request({ url: `/goods/${id}`, method: 'get', params })
}

/** 我的商品列表（含已下架）—— GET /api/goods/mine */
export function listMyGoods(params) {
  return request({ url: '/goods/mine', method: 'get', params })
}

/** 商品删除接口 —— DELETE /api/goods/{id} */
export function deleteGoods(id) {
  return request({ url: `/goods/${id}`, method: 'delete' })
}
