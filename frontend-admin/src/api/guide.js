import request from './request'

export function getGuideList(category) {
  return request.get('/gov/guide/list', { params: { category } })
}

export function getGuideCategories() {
  return request.get('/gov/guide/categories')
}

export function getGuideDetail(id) {
  return request.get(`/gov/guide/${id}`)
}
