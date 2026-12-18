import request from '../utils/request'

// 用户认证
export const register = (data) => request.post('/api/user/register', data)
export const login = (data) => request.post('/api/user/login', data)
export const logout = () => request.post('/api/user/logout')
export const getUserInfo = () => request.get('/api/user/info')
