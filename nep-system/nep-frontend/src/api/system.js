import request from './request'

export function healthCheck() {
  return request({
    url: '/health',
    method: 'get'
  })
}
