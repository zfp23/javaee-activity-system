import request from '../utils/request'

// 报名
export const signup = (activityId) => request.post(`/api/signup/${activityId}`)
export const cancelSignup = (signupId) => request.post(`/api/signup/cancel/${signupId}`)
export const mySignup = () => request.get('/api/signup/my')
export const listSignup = (params) => request.get('/api/signup/list', { params })
export const activitySignup = (activityId) => request.get(`/api/signup/activity/${activityId}`)
export const reviewSignup = (signupId, status) => request.put(`/api/signup/review/${signupId}`, null, { params: { status } })
