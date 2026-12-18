import request from '../utils/request'

// 签到
export const checkin = (activityId, code) => request.post(`/api/checkin/${activityId}`, null, { params: { code } })
export const refreshCode = (activityId) => request.post(`/api/checkin/refresh-code/${activityId}`)
export const listActivityCheckin = (activityId) => request.get(`/api/checkin/activity/${activityId}`)
export const myCheckin = () => request.get('/api/checkin/my')

// 文件上传（表单）
export const uploadCover = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/api/file/cover', formData, { headers: { 'Content-Type': 'multipart/form-data' } })
}
export const uploadAttachments = (activityId, files) => {
  const formData = new FormData()
  files.forEach((f) => formData.append('files', f))
  return request.post(`/api/file/attachment/${activityId}`, formData, { headers: { 'Content-Type': 'multipart/form-data' } })
}
export const uploadAvatar = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/api/file/avatar', formData, { headers: { 'Content-Type': 'multipart/form-data' } })
}
export const listAttachments = (activityId) => request.get(`/api/file/attachment/list/${activityId}`)
export const deleteAttachment = (attachmentId) => request.delete(`/api/file/attachment/${attachmentId}`)

// 导出（返回 blob）
export const exportSignup = (activityId) => request.get(`/api/file/export/signup/${activityId}`, { responseType: 'blob' })
export const exportCheckin = (activityId) => request.get(`/api/checkin/export/${activityId}`, { responseType: 'blob' })
