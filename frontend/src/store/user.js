import { defineStore } from 'pinia'

/** 登录态：token / 角色 / 用户信息，localStorage 持久化。 */
export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('rxt_token') || '',
    role: Number(localStorage.getItem('rxt_role') || 0),
    username: localStorage.getItem('rxt_username') || '',
    userId: Number(localStorage.getItem('rxt_user_id') || 0)
  }),
  actions: {
    setSession(token, role, username, userId) {
      this.token = token
      this.role = role || 0
      this.username = username || ''
      this.userId = userId || 0
      localStorage.setItem('rxt_token', token)
      localStorage.setItem('rxt_role', String(role || 0))
      localStorage.setItem('rxt_username', username || '')
      localStorage.setItem('rxt_user_id', String(userId || 0))
    },
    logout() {
      this.token = ''
      this.role = 0
      this.username = ''
      this.userId = 0
      localStorage.removeItem('rxt_token')
      localStorage.removeItem('rxt_role')
      localStorage.removeItem('rxt_username')
      localStorage.removeItem('rxt_user_id')
    }
  }
})
