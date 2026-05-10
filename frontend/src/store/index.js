import { createStore } from 'vuex'

export default createStore({
  state() {
    return {
      token: localStorage.getItem('token') || '',
      userId: localStorage.getItem('userId') || '',
      username: localStorage.getItem('username') || '',
      role: localStorage.getItem('role') || ''
    }
  },
  mutations: {
    setLoginInfo(state, { token, userId, username, role }) {
      state.token = token
      state.userId = userId
      state.username = username
      state.role = role
      localStorage.setItem('token', token)
      localStorage.setItem('userId', userId)
      localStorage.setItem('username', username)
      localStorage.setItem('role', role)
    },
    logout(state) {
      state.token = ''
      state.userId = ''
      state.username = ''
      state.role = ''
      localStorage.removeItem('token')
      localStorage.removeItem('userId')
      localStorage.removeItem('username')
      localStorage.removeItem('role')
    }
  }
})
