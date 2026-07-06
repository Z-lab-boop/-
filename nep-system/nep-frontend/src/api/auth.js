import request from './request'

export function supervisorRegister(data) {
  return request({ url: '/supervisor/register', method: 'post', data })
}

export function supervisorLogin(data) {
  return request({ url: '/supervisor/login', method: 'post', data })
}

export function gridLogin(data) {
  return request({ url: '/grid/login', method: 'post', data })
}

export function adminLogin(data) {
  return request({ url: '/admin/login', method: 'post', data })
}
