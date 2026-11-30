import request from '../request.js'

export function credit(params) {
  return request({ url: '/risk/credit', method: 'get', params })
}
export function riskProfile(params) {
  return request({ url: '/risk/profile', method: 'get', params })
}
export function overview(params) {
  return request({ url: '/stats/overview', method: 'get', params })
}
export function salesStats(params) {
  return request({ url: '/stats/sales', method: 'get', params })
}
