import { defineStore } from 'pinia'
import { login as loginApi, logout as logoutApi, checkLogin } from '@/api/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    isLoggedIn: false,
    username: '',
    loading: false
  }),

  actions: {
    /**
     * 用户登录
     */
    async login(username, password) {
      this.loading = true
      try {
        const res = await loginApi(username, password)
        this.isLoggedIn = true
        this.username = res.data?.username || username
        return res
      } finally {
        this.loading = false
      }
    },

    /**
     * 用户登出
     */
    async logout() {
      this.loading = true
      try {
        await logoutApi()
        this.isLoggedIn = false
        this.username = ''
      } finally {
        this.loading = false
      }
    },

    /**
     * 检查登录状态
     */
    async checkLoginStatus() {
      try {
        const res = await checkLogin()
        this.isLoggedIn = res.data?.isLoggedIn || false
        this.username = res.data?.username || ''
      } catch {
        this.isLoggedIn = false
        this.username = ''
      }
    }
  }
})
