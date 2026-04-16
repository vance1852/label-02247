import request from "./request";

export function getExamList() {
  return request.get("/study/exam/list");
}

export function getExamDetail(id) {
  return request.get(`/study/exam/${id}`);
}

export function getExamQuestions(id) {
  return request.get(`/study/exam/${id}/questions`);
}

export function getAllExamQuestions(id) {
  return request.get(`/study/exam/${id}/questions/all`);
}

export function startExam(id) {
  return request.post(`/study/exam/${id}/start`);
}

export function submitExam(id, answers) {
  return request.post(`/study/exam/${id}/submit`, answers);
}

export function getExamRecord(id) {
  return request.get(`/study/exam/${id}/record`);
}

export function getExamResult(id) {
  return request.get(`/study/exam/${id}/result`);
}

export function getExamRecords() {
  return request.get("/study/exam/records");
}

export function addExamQuestion(data) {
  return request.post("/study/exam/question", data);
}

export function updateExamQuestion(id, data) {
  return request.put(`/study/exam/question/${id}`, data);
}

export function deleteExamQuestion(id) {
  return request.delete(`/study/exam/question/${id}`);
}
