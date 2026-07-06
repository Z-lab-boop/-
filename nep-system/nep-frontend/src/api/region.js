import request from './request'

export function getProvinces() {
  return request({ url: '/region/provinces', method: 'get' })
}

export function getCities(province) {
  return request({ url: '/region/cities', method: 'get', params: { province } })
}
