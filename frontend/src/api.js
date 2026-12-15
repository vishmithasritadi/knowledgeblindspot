import axios from 'axios'

export const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080',
})

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('kb_token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

export async function login(email, password) {
  const { data } = await api.post('/api/auth/login', { email, password })
  return data
}

export async function register(email, password, displayName) {
  const { data } = await api.post('/api/auth/register', { email, password, displayName })
  return data
}

export async function getSubjects(search = '') {
  const { data } = await api.get('/api/subjects', { params: search ? { search } : {} })
  return data
}

export async function getSubjectAssessments(subjectId) {
  const { data } = await api.get(`/api/assessments/subject/${subjectId}`)
  return data
}

export async function getAssessment(assessmentId) {
  const { data } = await api.get(`/api/assessments/${assessmentId}`)
  return data
}

export async function startAttempt(assessmentId) {
  const { data } = await api.post(`/api/attempts/assessment/${assessmentId}`)
  return data
}

export async function submitAttempt(attemptId, answers) {
  const { data } = await api.post(`/api/attempts/${attemptId}/submit`, { answers })
  return data
}

export async function getAttempts() {
  const { data } = await api.get('/api/attempts')
  return data
}

export async function getDiagnoses() {
  const { data } = await api.get('/api/analysis/diagnoses')
  return data
}

export async function getRecommendations() {
  const { data } = await api.get('/api/recommendations')
  return data
}

export async function getFollowUp(conceptId) {
  const { data } = await api.get(`/api/diagnostics/follow-up/${conceptId}`)
  return data
}
