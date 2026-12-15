import request from '../request.js'

// 由《概要设计说明书》3.3 接口清单生成，共 4 个接口

/** 采购需求发布接口 —— POST /api/purchase */
export function purchase(data) {
  return request({ url: '/purchase', method: 'post', data })
}

/** 采购需求浏览接口 —— GET /api/purchase */
export function listPurchase(params) {
  return request({ url: '/purchase', method: 'get', params })
}

/** 智能匹配推送接口 —— GET /api/purchase/{id}/match */
export function getPurchaseMatch(id, params) {
  return request({ url: `/purchase/${id}/match`, method: 'get', params })
}

/** 需求响应接口 —— POST /api/purchase/{id}/respond */
export function respond(id, data) {
  return request({ url: `/purchase/${id}/respond`, method: 'post', data })
}

/** 报价列表 —— GET /api/purchase/{id}/responses */
export function listResponses(id, params) {
  return request({ url: `/purchase/${id}/responses`, method: 'get', params })
}
/** 采纳报价 —— PUT /api/purchase/{id}/responses/{responseId}/adopt */
export function adoptResponse(id, responseId, data) {
  return request({ url: `/purchase/${id}/responses/${responseId}/adopt`, method: 'put', data })
}

/** 关闭采购需求 —— PUT /api/purchase/{id}/close */
export function closePurchase(id) {
  return request({ url: `/purchase/${id}/close`, method: 'put' })
}
