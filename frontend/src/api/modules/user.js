import request from '../request.js'

// 由《概要设计说明书》3.3 接口清单生成，共 4 个接口

/** 个人信息查看接口 —— GET /api/user/profile */
export function listUserProfile(params) {
  return request({ url: '/user/profile', method: 'get', params })
}

/** 个人信息修改接口 —— PUT /api/user/profile */
export function updateUserProfile(data) {
  return request({ url: '/user/profile', method: 'put', data })
}

/** 实名认证提交接口 —— POST /api/user/verify */
export function verify(data) {
  return request({ url: '/user/verify', method: 'post', data })
}

/** 密码修改接口 —— PUT /api/user/password */
export function updateUserPassword(data) {
  return request({ url: '/user/password', method: 'put', data })
}
