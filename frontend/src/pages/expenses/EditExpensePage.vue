<template>
  <q-page class="flex flex-center" padding>
    <q-card class="q-pa-md" style="max-width: 720px; width: 100%">
      <q-card-section>
        <div class="text-h6 text-center">Edit Expense</div>
      </q-card-section>

      <q-card-section>
        <q-form @submit.prevent="updateExpense">
          <!-- Title -->
          <q-input v-model="form.title" label="Title" outlined required />

          <!-- Amount -->
          <q-input v-model.number="form.amount" label="Amount" type="number" outlined required />

          <!-- Category (Existing only) -->
          <q-select
            v-model="form.category"
            :options="categoryOptions"
            label="Category"
            outlined
            required
          />

          <!-- Date -->
          <q-input v-model="form.date" label="Date" type="date" :max="today" outlined required />

          <div class="row justify-end q-mt-md">
            <q-btn flat label="Cancel" @click="$router.back()" />
            <q-btn color="primary" label="Update" type="submit" />
          </div>
        </q-form>
      </q-card-section>
    </q-card>
  </q-page>
</template>

<script setup>
import { reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useExpenseStore } from 'src/stores/expense-store'
import { useCategoryStore } from 'src/stores/category-store'
import { useUserStore } from 'src/stores/user-store'
import { Notify } from 'quasar'

const router = useRouter()
const route = useRoute()
const expenseStore = useExpenseStore()
const categoryStore = useCategoryStore()
const userStore = useUserStore()

const form = reactive({
  id: null,
  title: '',
  amount: null,
  category: '',
  date: '',
})

const today = new Date().toISOString().split('T')[0]

const categoryOptions = computed(() => categoryStore.categories.map((c) => c.name))

onMounted(async () => {
  // Ensure user and categories are loaded
  if (!userStore.user) {
    await userStore.fetchUserFromToken()
  }
  await categoryStore.fetchCategories()

  const expenseId = route.params.id
  const expense = await expenseStore.getById(expenseId)

  if (!expense) {
    Notify.create({ type: 'negative', message: 'Expense not found' })
    router.back()
    return
  }

  // Fill form with existing expense data
  form.id = userStore.user?.id
  form.title = expense.title
  form.amount = expense.amount
  form.category = expense.category
  form.date = expense.date
})

async function updateExpense() {
  if (!form.title.trim()) {
    return Notify.create({ type: 'negative', message: 'Title is required' })
  }
  if (form.amount <= 0) {
    return Notify.create({ type: 'negative', message: 'Amount must be greater than zero' })
  }
  if (!form.category.trim()) {
    return Notify.create({ type: 'negative', message: 'Please select a category' })
  }
  if (!form.date) {
    return Notify.create({ type: 'negative', message: 'Date is required' })
  }
  if (form.date > today) {
    return Notify.create({ type: 'negative', message: 'Date cannot be in the future' })
  }

  try {
    await expenseStore.updateExpense(route.params.id, form)
    Notify.create({ type: 'positive', message: 'Expense updated successfully!' })
    router.push('/app/expenses')
  } catch (err) {
    console.error('Error updating expense:', err)
    Notify.create({ type: 'negative', message: 'Failed to update expense' })
  }
}
</script>
