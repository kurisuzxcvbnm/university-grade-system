import request from '../utils/request'

export const api = {
  // 认证
  login: data => request.post('/auth/login', data),
  me: () => request.get('/auth/me'),
  changePassword: data => request.post('/auth/change-password', data),

  // 概览与基础数据
  dashboard: () => request.get('/dashboard'),
  meta: () => request.get('/meta'),
  logs: limit => request.get('/logs', { params: { limit } }),
  academicList: (resource, params) => request.get(`/academic/${resource}`, { params }),
  academicSave: (resource, data) => request.post(`/academic/${resource}`, data),
  academicUpdate: (resource, data) => request.put(`/academic/${resource}`, data),
  academicDelete: (resource, id) => request.delete(`/academic/${resource}/${id}`),

  // 选课
  enrollments: params => request.get('/enrollments', { params }),
  enroll: data => request.post('/enrollments', data),
  unenroll: id => request.delete(`/enrollments/${id}`),

  // 成绩
  grades: params => request.get('/grades', { params }),
  saveGrade: data => request.post('/grades', data),
  batchSaveGrades: data => request.post('/grades/batch', data),
  submitGrades: data => request.post('/grades/submit', data),
  reviewGrades: data => request.post('/grades/review', data),
  exportGradesUrl: params => {
    const qs = new URLSearchParams()
    Object.entries(params || {}).forEach(([k, v]) => { if (v !== null && v !== undefined && v !== '') qs.append(k, v) })
    return '/api/grades/export?' + qs.toString()
  },

  // 统计
  statisticsOverview: () => request.get('/statistics/overview'),
  teacherAnalysis: tcId => request.get(`/statistics/teacher/${tcId}`),
  transcript: studentId => request.get('/statistics/transcript', { params: { studentId } }),

  // 复核申请
  appeals: status => request.get('/appeals', { params: { status } }),
  createAppeal: data => request.post('/appeals', data),
  handleAppeal: (id, data) => request.put(`/appeals/${id}/handle`, data)
}
