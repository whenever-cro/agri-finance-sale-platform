import request from '../request.js'

// 由《概要设计说明书》3.3 接口清单生成，共 4 个接口

/** 文章发布接口 —— POST /api/knowledge */
export function knowledge(data) {
  return request({ url: '/knowledge', method: 'post', data })
}

/** 分类列表接口 —— GET /api/knowledge/categories */
export function listKnowledgeCategories(params) {
  return request({ url: '/knowledge/categories', method: 'get', params })
}

/** 文章浏览接口 —— GET /api/knowledge */
export function listKnowledge(params) {
  return request({ url: '/knowledge', method: 'get', params })
}

/** 文章详情接口 —— GET /api/knowledge/{id} */
export function getKnowledge(id, params) {
  return request({ url: `/knowledge/${id}`, method: 'get', params })
}

/** 文章编辑接口 —— PUT /api/knowledge/{id} */
export function updateKnowledge(id, data) {
  return request({ url: `/knowledge/${id}`, method: 'put', data })
}

/** 文章上下架接口 —— PUT /api/knowledge/{id}/status */
export function updateKnowledgeStatus(id, data) {
  return request({ url: `/knowledge/${id}/status`, method: 'put', data })
}

/** 文章删除接口 —— DELETE /api/knowledge/{id} */
export function deleteKnowledge(id) {
  return request({ url: `/knowledge/${id}`, method: 'delete' })
}
