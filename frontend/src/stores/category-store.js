// src/stores/category-store.js
import { defineStore } from 'pinia'
import * as api from 'src/api/categories'
import { Notify } from 'quasar'

export const useCategoryStore = defineStore('category', {
  state: () => ({
    categories: [],
    loading: false,
    error: null,
  }),
  getters: {
    mapById: (s) => s.categories.reduce((acc, c) => ((acc[c.id] = c), acc), {}),
  },
  actions: {
    handleError(custom, err) {
      console.error(custom, err)
      this.error = err?.response?.data?.message || err.message
      Notify.create({ type: 'negative', message: `${custom}: ${this.error}` })
    },
    async fetchCategories() {
      this.loading = true
      try {
        const { data } = await api.fetchCategories()
        this.categories = Array.isArray(data) ? data : []
      } catch (err) {
        this.handleError('Failed to get categories', err)
      } finally {
        this.loading = false
      }
    },
    async addCategory(payload) {
      try {
        const { data } = await api.createCategory(payload)
        this.categories.push(data)
        Notify.create({ type: 'positive', message: 'Category added' })
        return data
      } catch (err) {
        this.handleError('Create category failed', err)
        throw err
      }
    },
    async updateCategory(id, payload) {
      try {
        const { data } = await api.updateCategory(id, payload)
        const idx = this.categories.findIndex((c) => `${c.id}` === `${id}`)
        if (idx !== -1) this.categories.splice(idx, 1, data)
        Notify.create({ type: 'info', message: 'Category updated' })
        return data
      } catch (err) {
        this.handleError('Update category failed', err)
        throw err
      }
    },
    async deleteCategory(id) {
      try {
        await api.deleteCategory(id)
        this.categories = this.categories.filter((c) => `${c.id}` !== `${id}`)
        Notify.create({ type: 'negative', message: 'Category deleted' })
      } catch (err) {
        // backend may send error when category has expenses
        this.handleError('Delete category failed', err)
        throw err
      }
    },
  },
})
