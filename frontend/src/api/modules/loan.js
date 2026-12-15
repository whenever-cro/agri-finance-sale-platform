import request from '../request.js'

// 由《概要设计说明书》3.3 接口清单生成，共 4 个接口

/** 放款登记接口 —— POST /api/loan/disburse */
export function disburse(data) {
  return request({ url: '/loan/disburse', method: 'post', data })
}

/** 放款进度查询接口 —— GET /api/loan/{applyId}/progress */
export function getLoanProgress(applyId, params) {
  return request({ url: `/loan/${applyId}/progress`, method: 'get', params })
}

/** 还款计划查询接口 —— GET /api/loan/{applyId}/repayment */
export function getLoanRepayment(applyId, params) {
  return request({ url: `/loan/${applyId}/repayment`, method: 'get', params })
}

/** 按期还款登记接口 —— POST /api/loan/{applyId}/repay */
export function repayLoan(applyId, data) {
  return request({ url: `/loan/${applyId}/repay`, method: 'post', data })
}

/** 融资订单管理接口 —— GET /api/loan/admin/list */
export function listAdminList(params) {
  return request({ url: '/loan/admin/list', method: 'get', params })
}

/** 待放款申请列表 —— GET /api/loan/pending */
export function listLoanPending(params) {
  return request({ url: '/loan/pending', method: 'get', params })
}
