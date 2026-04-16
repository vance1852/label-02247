import request from "./request";

export function getExamList() {
  return request.get("/study/exam/list");
}

export function getExamDetail(id) {
  return request.get(`/study/exam/${id}`);
}

export function getExamQuestions(examId) {
  return request.get(`/study/exam/${examId}/questions`);
}

export function startExam(examId) {
  return request.post(`/study/exam/${examId}/start`);
}

export function submitExam(examId, data) {
  return request.post(`/study/exam/${examId}/submit`, data);
}

export function getExamRecord(examId) {
  return request.get(`/study/exam/${examId}/record`);
}

export function getMyExamRecords() {
  return request.get("/study/exam/records");
}

export function addExamQuestions(examId, questions) {
  return request.post(`/study/exam/${examId}/questions`, questions);
}
