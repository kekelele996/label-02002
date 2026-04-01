import request from './request'

/**
 * 用户登录
 */
export const login = (username, password) => {
  return request.post('/api/login', { username, password })
}

/**
 * 用户登出
 */
export const logout = () => {
  return request.post('/api/logout')
}

/**
 * 检查登录状态
 */
export const checkLogin = () => {
  return request.get('/api/login')
}
