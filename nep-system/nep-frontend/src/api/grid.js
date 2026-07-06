import request from './request'

export function getGridTasks(gridWorkerId) {
  return request({ url: '/grid/tasks', method: 'get', params: { gridWorkerId } })
}

export function getGridTaskDetail(feedbackId) {
  return request({ url: `/grid/task/${feedbackId}`, method: 'get' })
}

export function submitAqi(data) {
  return request({ url: '/aqi/submit', method: 'post', data })
}
