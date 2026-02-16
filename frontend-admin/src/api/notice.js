import request from './request'

export function getNoticeList(params) {
  return request.get('/oa/notice/list', { params })
}

export function getLatestNotices(limit = 5) {
  return request.get('/oa/notice/latest', { params: { limit } })
}

export function getNoticeDetail(id) {
  return request.get(`/oa/notice/${id}`)
}
