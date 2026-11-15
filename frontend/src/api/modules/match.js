import request from '../request.js'

// 由《概要设计说明书》3.3 接口清单生成，共 4 个接口

/** 授信评估发起接口 —— POST /api/match/evaluate/{applyId} */
export function evaluate(applyId, data) {
  return request({ url: `/match/evaluate/${applyId}`, method: 'post', data })
}

/** 联合贷款匹配接口 —— GET /api/match/recommend/{applyId} */
export function getMatchRecommend(applyId, params) {
  return request({ url: `/match/recommend/${applyId}`, method: 'get', params })
}

/** 联合组确认接口 —— POST /api/match/{groupId}/confirm */
export function confirm(groupId, data) {
  return request({ url: `/match/${groupId}/confirm`, method: 'post', data })
}

/** 匹配结果查询接口 —— GET /api/match/result/{applyId} */
export function getMatchResult(applyId, params) {
  return request({ url: `/match/result/${applyId}`, method: 'get', params })
}
