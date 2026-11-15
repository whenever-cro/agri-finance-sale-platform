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
