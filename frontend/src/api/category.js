import request from '../utils/request'

// 分类
export const listCategory = (params) => request.get('/api/category/list', { params })
export const allCategory = () => request.get('/api/category/all')
export const addCategory = (data) => request.post('/api/category', data)
export const updateCategory = (data) => request.put('/api/category', data)
export const deleteCategory = (id) => request.delete(`/api/category/${id}`)

// 地点
export const listLocation = (params) => request.get('/api/location/list', { params })
export const allLocation = () => request.get('/api/location/all')
export const addLocation = (data) => request.post('/api/location', data)
export const updateLocation = (data) => request.put('/api/location', data)
export const deleteLocation = (id) => request.delete(`/api/location/${id}`)
