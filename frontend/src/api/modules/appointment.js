import request from '../request.js'

// 由《概要设计说明书》3.3 接口清单生成，共 3 个接口

/** 预约申请接口 —— POST /api/appointment */
export function appointment(data) {
  return request({ url: '/appointment', method: 'post', data })
}

/** 预约确认接口 —— PUT /api/appointment/{id}/confirm */
export function updateAppointmentConfirm(id, data) {
  return request({ url: `/appointment/${id}/confirm`, method: 'put', data })
}

/** 预约完成接口 —— PUT /api/appointment/{id}/complete */
export function completeAppointment(id) {
  return request({ url: `/appointment/${id}/complete`, method: 'put' })
}

/** 预约取消接口 —— PUT /api/appointment/{id}/cancel */
export function cancelAppointment(id) {
  return request({ url: `/appointment/${id}/cancel`, method: 'put' })
}

/** 预约记录接口 —— GET /api/appointment */
export function listAppointment(params) {
  return request({ url: '/appointment', method: 'get', params })
}
