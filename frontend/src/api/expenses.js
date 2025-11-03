// src/api/expenses.js
import { api } from 'boot/axios'

export async function fetchExpenses() {
  return api.get('/api/expenses') // adjust endpoint if needed
}

export async function createExpense(payload) {
  // payload should already contain userId, title, amount, date, category
  return api.post('/api/expenses', payload)
}

export async function updateExpense(id, payload) {
  return api.put(`/api/expenses/${id}`, payload)
}

export async function deleteExpense(id) {
  return api.delete(`/api/expenses/${id}`)
}
