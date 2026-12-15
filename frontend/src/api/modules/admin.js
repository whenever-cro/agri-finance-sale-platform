import request from '../request.js'

// 由《概要设计说明书》3.3 接口清单生成，共 8 个接口

/** 用户管理接口 —— GET /api/admin/users */
export function listAdminUsers(params) {
  return request({ url: '/admin/users', method: 'get', params })
}

/** 用户管理接口 —— PUT /api/admin/users/{id}/status */
export function updateUsersStatus(id, data) {
  return request({ url: `/admin/users/${id}/status`, method: 'put', data })
}

/** 商品管理接口 —— GET /api/admin/goods */
export function listAdminGoods(params) {
  return request({ url: '/admin/goods', method: 'get', params })
}

/** 商品管理接口 —— PUT /api/admin/goods/{id}/takedown */
export function updateGoodsTakedown(id, data) {
  return request({ url: `/admin/goods/${id}/takedown`, method: 'put', data })
}

/** 融资订单监控接口 —— GET /api/admin/finance */
export function listAdminFinance(params) {
  return request({ url: '/admin/finance', method: 'get', params })
}

/** 合作方审核接口 —— GET /api/admin/partners */
export function listAdminPartners(params) {
  return request({ url: '/admin/partners', method: 'get', params })
}

/** 合作方审核接口 —— PUT /api/admin/partners/{id}/audit */
export function updatePartnersAudit(id, data) {
  return request({ url: `/admin/partners/${id}/audit`, method: 'put', data })
}

/** 数据统计接口 —— GET /api/admin/stats */
export function listAdminStats(params) {
  return request({ url: '/admin/stats', method: 'get', params })
}

/** 实名认证审核列表 —— GET /api/admin/verify */
export function listAdminVerify(params) {
  return request({ url: '/admin/verify', method: 'get', params })
}

/** 实名认证审核 —— PUT /api/admin/verify/{id} */
export function updateVerifyAudit(id, data) {
  return request({ url: `/admin/verify/${id}`, method: 'put', data })
}

/** 专家管理列表 —— GET /api/admin/experts */
export function listAdminExperts(params) {
  return request({ url: '/admin/experts', method: 'get', params })
}

/** 专家启用 / 停用 —— PUT /api/admin/experts/{id}/status */
export function updateExpertStatus(id, data) {
  return request({ url: `/admin/experts/${id}/status`, method: 'put', data })
}
