import { defineStore } from 'pinia'
import { api } from '../api'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('ugs_token') || '',
    user: null,
    meta: null
  }),
  getters: {
    isAdmin: s => s.user?.role === 'ADMIN',
    isTeacher: s => s.user?.role === 'TEACHER',
    isStudent: s => s.user?.role === 'STUDENT',
    roleLabel: s => ({ ADMIN: '教务管理员', TEACHER: '任课教师', STUDENT: '在校学生' })[s.user?.role] || ''
  },
  actions: {
    async login(username, password) {
      const res = await api.login({ username, password })
      this.token = res.data.token
      this.user = res.data.user
      localStorage.setItem('ugs_token', this.token)
      return this.user
    },
    async loadUser() {
      if (!this.token) return null
      const res = await api.me()
      this.user = res.data
      return this.user
    },
    async loadMeta() {
      const res = await api.meta()
      this.meta = res.data
      return this.meta
    },
    logout() {
      this.token = ''
      this.user = null
      this.meta = null
      localStorage.removeItem('ugs_token')
    }
  }
})
