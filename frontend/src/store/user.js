import { defineStore } from 'pinia'

/** 登录态：token / 角色 / 用户信息，localStorage 持久化。 */
export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('rxt_token') || '',
    role: Number(localStorage.getItem('rxt_role') || 0),
    username: localStorage.getItem('rxt_username') || ''
  }),
  actions: {
    setSession(token, role, username) {
      this.token = token
      this.role = role
      this.username = username
      localStorage.setItem('rxt_token', token)
      localStorage.setItem('rxt_role', String(role))
      localStorage.setItem('rxt_username', username || '')
    },
    logout() {
      this.token = ''
      this.role = 0
      this.username = ''
      localStorage.removeItem('rxt_token')
      localStorage.removeItem('rxt_role')
      localStorage.removeItem('rxt_username')
    }
  }
})
