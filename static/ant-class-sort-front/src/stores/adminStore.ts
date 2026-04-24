import { defineStore } from 'pinia'

interface AdminState {
  empId: number | null
  name: string
  role: string
  token: string | null
}

export const useAdminStore = defineStore('admin', {
  state: (): AdminState => ({
    // 先用本地 mock，后续可由登录接口覆盖
    empId: 1,
    name: '管理员',
    role: '管理员',
    token: 'mock-token',
  }),
  actions: {
    setAuth(payload: { empId: number; name: string; role: string; token: string }) {
      this.empId = payload.empId
      this.name = payload.name
      this.role = payload.role
      this.token = payload.token

      localStorage.setItem('empId', String(payload.empId))
      localStorage.setItem('adminName', payload.name)
      localStorage.setItem('adminRole', payload.role)
      localStorage.setItem('token', payload.token)
    },
    loadFromStorage() {
      const empId = localStorage.getItem('empId')
      const name = localStorage.getItem('adminName')
      const role = localStorage.getItem('adminRole')
      const token = localStorage.getItem('token')

      if (empId) this.empId = Number(empId) || 0
      if (name) this.name = name
      if (role) this.role = role
      if (token) this.token = token
    },
    clear() {
      this.empId = null
      this.name = '管理员'
      this.role = '管理员'
      this.token = null

      localStorage.removeItem('empId')
      localStorage.removeItem('adminName')
      localStorage.removeItem('adminRole')
      localStorage.removeItem('token')
    },
  },
})

