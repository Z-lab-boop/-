import request from './request'

export function getFeedbackList(params) {
  return request({ url: '/admin/feedback/list', method: 'get', params })
}

export function getFeedbackDetail(id) {
  return request({ url: `/admin/feedback/${id}`, method: 'get' })
}

export function getAvailableWorkers(params) {
  return request({ url: '/admin/grid/available', method: 'get', params })
}

export function assignFeedback(data) {
  return request({ url: '/admin/feedback/assign', method: 'post', data })
}

export function getAqiList(params) {
  return request({ url: '/admin/aqi/list', method: 'get', params })
}

export function getAqiDetail(id) {
  return request({ url: `/admin/aqi/${id}`, method: 'get' })
}
