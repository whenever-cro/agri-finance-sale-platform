import request from '../request.js'

// 由《概要设计说明书》3.3 接口清单生成，共 5 个接口

/** 待审列表接口 —— GET /api/audit/pending */
export function listAuditPending(params) {
  return request({ url: '/audit/pending', method: 'get', params })
}

/** 审核详情接口 —— GET /api/audit/{applyId} */
export function getAudit(applyId, params) {
  return request({ url: `/audit/${applyId}`, method: 'get', params })
}

/** 风控信息接口 —— GET /api/audit/{applyId}/risk */
export function getAuditRisk(applyId, params) {
  return request({ url: `/audit/${applyId}/risk`, method: 'get', params })
}

/** 审核决策提交接口 —— POST /api/audit/{applyId}/decision */
export function decision(applyId, data) {
  return request({ url: `/audit/${applyId}/decision`, method: 'post', data })
}

/** 审核记录查询接口 —— GET /api/audit/records */
export function listAuditRecords(params) {
  return request({ url: '/audit/records', method: 'get', params })
}
