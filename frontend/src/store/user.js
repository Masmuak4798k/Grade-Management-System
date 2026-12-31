import { defineStore } from 'pinia'
import { authApi } from '../api'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    info: JSON.parse(localStorage.getItem('userInfo') || 'null')
  }),
  getters: {
    role: (state) => state.info?.role || '',
    realName: (state) => state.info?.realName || '',
    isAdmin: (state) => state.info?.role === 'ADMIN',
    isTeacher: (state) => state.info?.role === 'TEACHER',
    isStudent: (state) => state.info?.role === 'STUDENT'
  },
  actions: {
    async login(payload) {
      const data = await authApi.login(payload)
      this.token = data.token
      this.info = data
      localStorage.setItem('token', data.token)
      localStorage.setItem('userInfo', JSON.stringify(data))
      return data
    },
    async refresh() {
      const data = await authApi.me()
      this.info = data
      localStorage.setItem('userInfo', JSON.stringify(data))
      return data
    },
    logout() {
      this.token = ''
      this.info = null
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
    }
  }
})
