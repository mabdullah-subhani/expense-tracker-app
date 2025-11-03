// src/stores/user-store.js
import { defineStore } from 'pinia'
import {
  login as apiLogin,
  register as apiRegister,
  me as apiMe,
  updateUsername,
  updateEmail,
  updatePassword,
} from 'src/api/auth'
import { Notify } from 'quasar'

export const useUserStore = defineStore('user', {
  state: () => ({
    user: JSON.parse(localStorage.getItem('user') || 'null'),
    token: localStorage.getItem('token') || null,
    loading: false,
    error: null,
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
    username: (state) => state.user?.username || state.user?.name || null,
  },

  actions: {
    // Set user session in state + localStorage
    setSession(token, user) {
      this.token = token
      this.user = user
      localStorage.setItem('token', token)
      localStorage.setItem('user', JSON.stringify(user))
    },

    // Clear user session
    clearSession() {
      this.token = null
      this.user = null
      localStorage.removeItem('token')
      localStorage.removeItem('user')
    },

    // Login user
    async login(credentials) {
      this.loading = true
      this.error = null
      try {
        const { data } = await apiLogin(credentials)

        // Adjust according to your backend response
        const token = data?.data?.token || data?.token || data?.accessToken || data?.jwt
        const user = {
          id: data?.data?.userId || data?.userId || data?.id,
          username: data?.data?.username || data?.username,
          email: data?.data?.email || data?.email,
          roles: data?.data?.roles || data?.roles || [],
        }

        if (!token) throw new Error('No token returned from login')

        this.setSession(token, user)

        Notify.create({ type: 'positive', message: 'Login successful!' })
        return user
      } catch (err) {
        this.error = err.response?.data?.message || err.message || 'Login failed'
        Notify.create({ type: 'negative', message: this.error })
        throw this.error
      } finally {
        this.loading = false
      }
    },

    // Register user
    async register(payload) {
      this.loading = true
      this.error = null
      try {
        const { data } = await apiRegister(payload)
        Notify.create({ type: 'positive', message: 'Registration successful! Please login.' })
        return data
      } catch (err) {
        // Friendly message handling
        let message = err.response?.data?.message || err.message || 'Registration failed'

        // Check for common duplicate user error from backend
        if (message.includes('ClassNotFoundException') || message.includes('duplicate')) {
          message = 'This username or email is already registered.'
        }

        this.error = message
        Notify.create({ type: 'negative', message: this.error })
        throw this.error
      } finally {
        this.loading = false
      }
    },

    // Fetch current user profile
    async fetchProfile() {
      if (!this.token) return
      try {
        const { data } = await apiMe()
        this.user = data
        localStorage.setItem('user', JSON.stringify(this.user))
      } catch (err) {
        console.warn('Failed to fetch profile:', err)
      }
    },

    // Logout user
    logout() {
      this.clearSession()
      Notify.create({ type: 'info', message: 'Logged out successfully' })
    },

    // Load user from localStorage
    loadFromStorage() {
      const token = localStorage.getItem('token')
      const user = JSON.parse(localStorage.getItem('user') || 'null')
      this.token = token
      this.user = user
    },

    // Update user profile (username, email, password)
    async updateProfile(payload) {
      if (!this.user) throw new Error('No user loaded')
      const userId = this.user.id

      try {
        if (payload.username && payload.username !== this.user.username) {
          await updateUsername(userId, payload.username)
          this.user.username = payload.username
        }

        if (payload.email && payload.email !== this.user.email) {
          await updateEmail(userId, payload.email)
          this.user.email = payload.email
        }

        if (payload.password) {
          await updatePassword(userId, payload.password)
        }

        localStorage.setItem('user', JSON.stringify(this.user))
        Notify.create({ type: 'positive', message: 'Profile updated successfully!' })
        return this.user
      } catch (err) {
        const message = err.response?.data?.message || err.message || 'Profile update failed'
        Notify.create({ type: 'negative', message })
        throw message
      }
    },
  },
})
