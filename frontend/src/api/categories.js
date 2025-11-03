import { api } from 'src/boot/axios'

export async function fetchCategories() {
  return api.get('/api/categories')
}

export async function createCategory(payload) {
  // Ensure payload is an object with { name }
  return api.post('/api/categories', { name: payload.name })
}

export async function updateCategory(id, payload) {
  return api.put(`/api/categories/${id}`, { name: payload.name })
}

export async function deleteCategory(id) {
  return api.delete(`/api/categories/${id}`)
}
