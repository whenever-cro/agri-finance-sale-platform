import request from '../request.js'

// 由《概要设计说明书》3.3 接口清单生成，共 4 个接口

/** 公告发布接口 —— POST /api/notice */
export function notice(data) {
  return request({ url: '/notice', method: 'post', data })
}

/** 公告列表接口 —— GET /api/notice */
export function listNotice(params) {
  return request({ url: '/notice', method: 'get', params })
}

/** 管理端公告列表（含草稿 / 已下线）—— GET /api/notice/all */
export function listAllNotices(params) {
  return request({ url: '/notice/all', method: 'get', params })
}

/** 公告编辑接口 —— PUT /api/notice/{id} */
export function updateNotice(id, data) {
  return request({ url: `/notice/${id}`, method: 'put', data })
}

/** 公告删除接口 —— DELETE /api/notice/{id} */
export function deleteNotice(id, params) {
  return request({ url: `/notice/${id}`, method: 'delete', params })
}
