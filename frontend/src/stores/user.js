import { defineStore } from 'pinia'
import { ref } from 'vue'
import request from '../api/request'

export const useUserStore = defineStore('user', () => {
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))
  const token = ref(localStorage.getItem('token') || '')

  const login = async (username, password) => {
    const res = await request.post('/api/user/login', { username, password })
    token.value = res.data.token
    user.value = res.data.user
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('user', JSON.stringify(res.data.user))
    return res
  }

  const logout = () => {
    user.value = null
    token.value = ''
    localStorage.clear()
  }

  const fetchUser = async () => {
    const res = await request.get('/api/user/info')
    user.value = res.data
    localStorage.setItem('user', JSON.stringify(res.data))
  }

  return { user, token, login, logout, fetchUser }
})
