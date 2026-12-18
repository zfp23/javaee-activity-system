import request from '../utils/request'

// 活动
export const listActivity = (params) => request.get('/api/activity/list', { params })
export const getActivity = (id) => request.get(`/api/activity/${id}`)
export const addActivity = (data) => request.post('/api/activity', data)
export const updateActivity = (data) => request.put('/api/activity', data)
export const deleteActivity = (id) => request.delete(`/api/activity/${id}`)
export const changeActivityStatus = (id, status) => request.put(`/api/activity/${id}/status`, null, { params: { status } })
