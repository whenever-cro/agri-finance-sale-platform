import request from '../request.js'

// 由《概要设计说明书》3.3 接口清单生成，共 4 个接口

/** 用户注册接口 —— POST /api/auth/register */
export function register(data) {
  return request({ url: '/auth/register', method: 'post', data })
}

/** 用户登录接口 —— POST /api/auth/login */
export function login(data) {
  return request({ url: '/auth/login', method: 'post', data })
}

/** 用户登出接口 —— POST /api/auth/logout */
export function logout(data) {
  return request({ url: '/auth/logout', method: 'post', data })
}

/** 令牌刷新接口 —— POST /api/auth/refresh */
export function refresh(data) {
  return request({ url: '/auth/refresh', method: 'post', data })
}
