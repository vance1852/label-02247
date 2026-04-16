import request from './request'

export function getExamList() {
  return request.get('/study/exam/list')
}

export function getExamDetail(id) {
  return request.get(`/study/exam/${id}`)
}

export function getExamQuestions(id) {
  return request.get(`/study/exam/${id}/questions`)
}

export function submitExam(id, answers) {
  return request.post(`/study/exam/${id}/submit`, answers)
}

export function getExamResult(id) {
  return request.get(`/study/exam/${id}/result`)
}

export function getExamResults() {
  return request.get('/study/exam/results')
}
