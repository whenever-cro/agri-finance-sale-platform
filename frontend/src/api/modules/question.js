import request from '../request.js'

// 由《概要设计说明书》3.3 接口清单生成，共 5 个接口

/** 问题提交接口 —— POST /api/question */
export function question(data) {
  return request({ url: '/question', method: 'post', data })
}

/** 问题浏览接口 —— GET /api/question */
export function listQuestion(params) {
  return request({ url: '/question', method: 'get', params })
}

/** 专家回复接口 —— POST /api/question/{id}/answer */
export function answer(id, data) {
  return request({ url: `/question/${id}/answer`, method: 'post', data })
}

/** 追问接口 —— POST /api/question/{id}/followup */
export function createFollowup(id, data) {
  return request({ url: `/question/${id}/followup`, method: 'post', data })
}

/** 我的提问接口 —— GET /api/question/my */
export function listQuestionMy(params) {
  return request({ url: '/question/my', method: 'get', params })
}

/** 问题详情（含回复）—— GET /api/question/{id} */
export function getQuestion(id, params) {
  return request({ url: `/question/${id}`, method: 'get', params })
}

/** 问题结贴（标记已解决）—— PUT /api/question/{id}/resolve */
export function resolveQuestion(id) {
  return request({ url: `/question/${id}/resolve`, method: 'put' })
}
