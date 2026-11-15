import request from '../request.js'

// 由《概要设计说明书》3.3 接口清单生成，共 2 个接口

/** 专家列表接口 —— GET /api/expert */
export function listExpert(params) {
  return request({ url: '/expert', method: 'get', params })
}

/** 专家详情接口 —— GET /api/expert/{id} */
export function getExpert(id, params) {
  return request({ url: `/expert/${id}`, method: 'get', params })
}
