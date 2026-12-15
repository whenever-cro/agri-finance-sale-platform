import request from '../request.js'

// 由《概要设计说明书》3.3 接口清单生成，共 5 个接口

/** 融资申请提交接口 —— POST /api/finance/apply */
export function apply(data) {
  return request({ url: '/finance/apply', method: 'post', data })
}

/** 申请资料上传接口 —— POST /api/finance/{id}/materials */
export function createMaterials(id, data) {
  return request({ url: `/finance/${id}/materials`, method: 'post', data })
}

/** 申请记录查询接口 —— GET /api/finance/list */
export function listFinanceList(params) {
  return request({ url: '/finance/list', method: 'get', params })
}

/** 申请详情查询接口 —— GET /api/finance/{id} */
export function getFinance(id, params) {
  return request({ url: `/finance/${id}`, method: 'get', params })
}

/** 申请撤回接口 —— PUT /api/finance/{id}/withdraw */
export function updateFinanceWithdraw(id, data) {
  return request({ url: `/finance/${id}/withdraw`, method: 'put', data })
}

/** 驳回 / 撤回后重新提交 —— POST /api/finance/{id}/resubmit */
export function resubmitFinance(id, data) {
  return request({ url: `/finance/${id}/resubmit`, method: 'post', data })
}
