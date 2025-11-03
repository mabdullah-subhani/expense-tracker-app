// src/api/index.js
import axios from 'axios'

export const api = axios.create({
  baseURL: 'http://localhost:8082', // replace with your backend URL
  headers: { 'Content-Type': 'application/json' },
})

// attach JWT automatically
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})
