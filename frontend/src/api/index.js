import axios from 'axios'
import { ElMessage } from 'element-plus'

const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE || '/api',
  timeout: 20000
})

http.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body && body.code === 200) {
      return body.data
    }
    const message = body?.message || '请求失败'
    if (body?.code === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      if (!location.hash.includes('/login')) {
        location.hash = '#/login'
      }
    }
    ElMessage.error(message)
    return Promise.reject(new Error(message))
  },
  (error) => {
    ElMessage.error('网络异常：' + (error.message || '请求超时'))
    return Promise.reject(error)
  }
)

export const authApi = {
  login: (data) => http.post('/auth/login', data),
  me: () => http.get('/auth/me'),
  changePassword: (data) => http.put('/auth/password', data)
}

export const basicApi = {
  majors: (params) => http.get('/majors', { params }),
  saveMajor: (data) => http.post('/majors', data),
  deleteMajor: (id) => http.delete(`/majors/${id}`),
  classes: (params) => http.get('/classes', { params }),
  saveClass: (data) => http.post('/classes', data),
  deleteClass: (id) => http.delete(`/classes/${id}`),
  semesters: () => http.get('/semesters'),
  currentSemester: () => http.get('/semesters/current'),
  saveSemester: (data) => http.post('/semesters', data),
  setCurrentSemester: (id) => http.put(`/semesters/${id}/current`),
  deleteSemester: (id) => http.delete(`/semesters/${id}`)
}

export const studentApi = {
  page: (params) => http.get('/students', { params }),
  detail: (id) => http.get(`/students/${id}`),
  create: (data) => http.post('/students', data),
  update: (data) => http.put('/students', data),
  remove: (id) => http.delete(`/students/${id}`),
  resetPassword: (id) => http.put(`/students/${id}/password/reset`)
}

export const teacherApi = {
  page: (params) => http.get('/teachers', { params }),
  all: () => http.get('/teachers/all'),
  create: (data) => http.post('/teachers', data),
  update: (data) => http.put('/teachers', data),
  remove: (id) => http.delete(`/teachers/${id}`),
  resetPassword: (id) => http.put(`/teachers/${id}/password/reset`)
}

export const courseApi = {
  page: (params) => http.get('/courses', { params }),
  all: () => http.get('/courses/all'),
  save: (data) => http.post('/courses', data),
  remove: (id) => http.delete(`/courses/${id}`)
}

export const offeringApi = {
  page: (params) => http.get('/offerings', { params }),
  detail: (id) => http.get(`/offerings/${id}`),
  students: (id) => http.get(`/offerings/${id}/students`),
  save: (data) => http.post('/offerings', data),
  remove: (id) => http.delete(`/offerings/${id}`)
}

export const scoreApi = {
  auditPage: (params) => http.get('/scores', { params }),
  audit: (id, data) => http.post(`/scores/${id}/audit`, data),
  logs: (id) => http.get(`/scores/${id}/logs`)
}

export const teacherWorkApi = {
  offerings: (params) => http.get('/teacher/offerings', { params }),
  students: (id) => http.get(`/teacher/offerings/${id}/students`),
  saveScores: (data) => http.post('/teacher/scores/batch', data)
}

export const studentWorkApi = {
  profile: () => http.get('/student/profile'),
  selectable: (params) => http.get('/student/selectable', { params }),
  selections: (params) => http.get('/student/selections', { params }),
  select: (offeringId) => http.post(`/student/selections/${offeringId}`),
  drop: (selectionId) => http.delete(`/student/selections/${selectionId}`),
  scores: (params) => http.get('/student/scores', { params }),
  summary: () => http.get('/student/summary')
}

export const statsApi = {
  overview: () => http.get('/stats/overview'),
  distribution: (offeringId) => http.get('/stats/distribution', { params: { offeringId } }),
  classRanking: (classId) => http.get('/stats/class-ranking', { params: { classId } }),
  courseAverage: (semesterId) => http.get('/stats/course-average', { params: { semesterId } }),
  failWarning: (params) => http.get('/stats/fail-warning', { params })
}

export default http
