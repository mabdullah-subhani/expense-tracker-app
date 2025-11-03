// src/api/auth.js
import { api } from 'boot/axios' // use the same instance
export const login = (payload) => api.post('/auth/login', payload)
export const register = (payload) => api.post('/auth/register', payload)
export const me = () => api.get('/auth/me')

// Profile updates
export const updateUsername = (userId, username) =>
  api.patch(`/auth/update/username/${userId}`, { username })

export const updateEmail = (userId, email) => api.patch(`/auth/update/email/${userId}`, { email })

export const updatePassword = (userId, password) =>
  api.patch(`/auth/update/password/${userId}`, { password })
