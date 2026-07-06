import request from './request'

export function submitFeedback(data) {
  return request({ url: '/feedback', method: 'post', data })
}

export function getMyFeedback(supervisorId) {
  return request({ url: '/feedback/my', method: 'get', params: { supervisorId } })
}
