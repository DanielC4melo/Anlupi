import axios from 'axios';

// Como o package.json tem "proxy": "http://localhost:8080",
// todas as chamadas /api/* vão automaticamente para o backend.

const makeAuth = (email, password) => ({
  headers: {
    Authorization: 'Basic ' + btoa(`${email}:${password}`)
  }
});

// ---- Assignments ----
export const getAssignments = (email, password) =>
  axios.get('/api/assignments', makeAuth(email, password));

export const createAssignment = (data, email, password) =>
  axios.post('/api/assignments', data, makeAuth(email, password));

// ---- Submissions ----
export const submitAnswer = (data, email, password) =>
  axios.post('/api/submissions', data, makeAuth(email, password));

export const getPendingSubmissions = (email, password) =>
  axios.get('/api/submissions/pending', makeAuth(email, password));

export const approveSubmission = (id, data, email, password) =>
  axios.put(`/api/submissions/${id}/approve`, data, makeAuth(email, password));

export const getReleasedSubmissions = (alunoId, email, password) =>
  axios.get(`/api/submissions/released?alunoId=${alunoId}`, makeAuth(email, password));
