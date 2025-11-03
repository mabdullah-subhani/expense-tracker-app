import { defineStore } from 'pinia'
import { fetchExpenses, createExpense, updateExpense, deleteExpense } from 'src/api/expenses'
import { Notify } from 'quasar'
import { useUserStore } from './user-store' // to get logged-in user ID

export const useExpenseStore = defineStore('expense', {
  state: () => ({
    expenses: [],
    loading: false,
    error: null,
    meta: { total: 0 },
  }),

  getters: {
    totalExpense: (state) => state.expenses.reduce((sum, e) => sum + Number(e.amount || 0), 0),
    getById: (state) => (id) => state.expenses.find((e) => `${e.id}` === `${id}`),
  },

  actions: {
    handleError(custom, err) {
      console.error(custom, err)
      this.error = err?.response?.data?.message || err.message
      Notify.create({ type: 'negative', message: `${custom}: ${this.error}` })
    },

    async fetchExpenses() {
      this.loading = true
      this.error = null
      try {
        const { data } = await fetchExpenses() // call the standalone API function
        this.expenses = Array.isArray(data) ? data : []
        this.meta.total = this.expenses.length
        console.log('Fetched expenses:', this.expenses)
      } catch (err) {
        this.handleError('Failed to fetch expenses', err)
      } finally {
        this.loading = false
      }
    },

    async addExpense(payload) {
      try {
        // Attach current user ID from user store
        const userStore = useUserStore()
        payload.id = userStore.user?.id

        console.log('Sending expense payload:', payload)
        const { data } = await createExpense(payload)
        console.log('Backend response:', data)
        this.expenses.unshift(data)
        this.meta.total++
        Notify.create({ type: 'positive', message: 'Expense added successfully' })
        return data
      } catch (err) {
        console.error('Add expense failed:', err.response || err)
        this.handleError('Add expense failed', err)
        throw err
      }
    },

    async updateExpense(expenseId, payload) {
      try {
        const { data } = await updateExpense(expenseId, payload)
        const idx = this.expenses.findIndex((e) => `${e.id}` === `${expenseId}`)
        if (idx !== -1) this.expenses.splice(idx, 1, data)
        Notify.create({ type: 'positive', message: 'Expense updated successfully' })
        return data
      } catch (err) {
        this.handleError('Update failed', err)
        throw err
      }
    },

    async deleteExpense(expenseId) {
      try {
        await deleteExpense(expenseId)
        this.expenses = this.expenses.filter((e) => `${e.id}` !== `${expenseId}`)
        this.meta.total--
        Notify.create({ type: 'negative', message: 'Expense deleted' })
      } catch (err) {
        this.handleError('Delete failed', err)
        throw err
      }
    },
  },
})
