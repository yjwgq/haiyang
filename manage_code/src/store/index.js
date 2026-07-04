import { createStore } from 'vuex'

export default createStore({
  state: { token: localStorage.getItem('TOKEN') || '' },
  mutations: {
    setToken(state, t) { state.token = t; localStorage.setItem('TOKEN', t) }
  }
})


