import request from './request'

export function getPolicyList(params) {
  return request.get('/gov/policy/list', { params })
}

export function getPolicyDetail(id) {
  return request.get(`/gov/policy/${id}`)
}

export function getPolicyCategories() {
  return request.get('/gov/policy/categories')
}
