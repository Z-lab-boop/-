import request from './request'

export function getProvinceExceed() {
  return request({ url: '/stat/province-exceed', method: 'get' })
}

export function getAqiDistribution() {
  return request({ url: '/stat/aqi-distribution', method: 'get' })
}

export function getAqiTrend() {
  return request({ url: '/stat/aqi-trend', method: 'get' })
}

export function getRealtime() {
  return request({ url: '/stat/realtime', method: 'get' })
}

export function getCoverage() {
  return request({ url: '/stat/coverage', method: 'get' })
}

export function getAllStats() {
  return Promise.all([
    getProvinceExceed(),
    getAqiDistribution(),
    getAqiTrend(),
    getRealtime(),
    getCoverage()
  ]).then(([provinceExceed, aqiDistribution, aqiTrend, realtime, coverage]) => ({
    provinceExceed: provinceExceed.data || [],
    aqiDistribution: aqiDistribution.data || [],
    aqiTrend: aqiTrend.data || [],
    realtime: realtime.data || {},
    coverage: coverage.data || {}
  }))
}
