import { defineStore } from 'pinia'
import { login, getCurrentUser } from '@/api/user'
import router from '@/router'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo') || 'null'),
    permissions: JSON.parse(localStorage.getItem('permissions') || '[]')
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
    username: (state) => state.userInfo?.username || '',
    realName: (state) => state.userInfo?.realName || '',
    roleName: (state) => state.userInfo?.roleName || ''
  },

  actions: {
    async login(loginData) {
      const res = await login(loginData)
      this.token = res.data.token
      this.userInfo = res.data.userInfo
      this.permissions = res.data.userInfo.permissions || []
      localStorage.setItem('token', res.data.token)
      localStorage.setItem('refreshToken', res.data.refreshToken)
      localStorage.setItem('userInfo', JSON.stringify(res.data.userInfo))
      localStorage.setItem('permissions', JSON.stringify(this.permissions))
    },

    async fetchUserInfo() {
      const res = await getCurrentUser()
      this.userInfo = res.data
      this.permissions = res.data.permissions || []
      localStorage.setItem('userInfo', JSON.stringify(res.data))
      localStorage.setItem('permissions', JSON.stringify(this.permissions))
    },

    logout() {
      this.token = ''
      this.userInfo = null
      this.permissions = []
      localStorage.removeItem('token')
      localStorage.removeItem('refreshToken')
      localStorage.removeItem('userInfo')
      localStorage.removeItem('permissions')
      router.push('/login')
    }
  }
})
