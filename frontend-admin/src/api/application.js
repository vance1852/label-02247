import request from './request'

export function getApplicationList(params) {
  return request.get('/gov/application/list', { params })
}

export function createApplication(data) {
  return request.post('/gov/application', data)
}

export function getApplicationDetail(id) {
  return request.get(`/gov/application/${id}`)
}

export function cancelApplication(id) {
  return request.delete(`/gov/application/${id}`)
}
