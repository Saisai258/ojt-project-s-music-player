import { createStore } from 'vuex'

export default createStore({
  state: {
    isAuthenticated: false,
    user: null,
    token: null
  },
  getters: {
    isAuthenticated: state => state.isAuthenticated,
    currentUser: state => state.user,
    authToken: state => state.token,
    userAvatar: state => state.user?.photoUrl || null
  },
  mutations: {
    SET_AUTH(state, { user, token }) {
      state.isAuthenticated = true
      state.user = user
      state.token = token
      localStorage.setItem('authUser', JSON.stringify(user))
      localStorage.setItem('token', token)
    },
    CLEAR_AUTH(state) {
      state.isAuthenticated = false
      state.user = null
      state.token = null
      localStorage.removeItem('authUser')
      localStorage.removeItem('token')
    },
    INITIALIZE_STORE(state) {
      const token = localStorage.getItem('token')
      const user = JSON.parse(localStorage.getItem('authUser'))
      if (token && user) {
        state.isAuthenticated = true
        state.user = user
        state.token = token
      }
    }
  },
  actions: {
    login({ commit }, { user, token }) {
      commit('SET_AUTH', { user, token })
    },
    logout({ commit }) {
      commit('CLEAR_AUTH')
    },
    initializeStore({ commit }) {
      commit('INITIALIZE_STORE')
    }
  },
  modules: {
  }
})