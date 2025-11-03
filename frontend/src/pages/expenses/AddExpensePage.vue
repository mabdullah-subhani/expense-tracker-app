<template>
  <q-page class="flex flex-center" padding>
    <q-card class="q-pa-md" style="max-width: 720px; width: 100%">
      <q-card-section>
        <div class="text-h6 text-center">Add Expense</div>
      </q-card-section>

      <q-card-section>
        <q-form @submit.prevent="save">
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
            hint="Select a saved category"
            :disable="categoryOptions.length === 0"
          />

          <!-- Date -->
          <q-input v-model="form.date" label="Date" type="date" :max="today" outlined required />

          <div class="row justify-end q-mt-md">
            <q-btn flat label="Cancel" @click="$router.back()" />
            <q-btn color="primary" label="Save" type="submit" />
          </div>
        </q-form>
      </q-card-section>
    </q-card>

    <!-- Dialog for no categories -->
    <q-dialog v-model="noCategoryDialog">
      <q-card>
        <q-card-section>
          <div class="text-h6">No Categories Found</div>
          <div class="text-body2 q-mt-sm">
            You don’t have any saved categories. Would you like to add one now?
          </div>
        </q-card-section>

        <q-card-actions align="right">
          <q-btn flat label="Cancel" v-close-popup />
          <q-btn color="primary" label="Add Category" @click="goToAddCategory" />
        </q-card-actions>
      </q-card>
    </q-dialog>
  </q-page>
</template>

<script setup>
import { reactive, ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useExpenseStore } from 'src/stores/expense-store'
import { useCategoryStore } from 'src/stores/category-store'
import { useUserStore } from 'src/stores/user-store'
import { Notify } from 'quasar'

const router = useRouter()
const expenseStore = useExpenseStore()
const categoryStore = useCategoryStore()
const userStore = useUserStore()

const form = reactive({
  id: userStore.user?.id || null,
  title: '',
  amount: null,
  category: '',
  date: '',
})

const today = new Date().toISOString().split('T')[0]
const noCategoryDialog = ref(false)

const categoryOptions = computed(() => categoryStore.categories.map((c) => c.name))

onMounted(async () => {
  if (!userStore.user) {
    await userStore.fetchUserFromToken()
  }

  await categoryStore.fetchCategories()

  // Show dialog if no categories exist
  if (categoryOptions.value.length === 0) {
    noCategoryDialog.value = true
  }
})

async function save() {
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
    form.id = userStore.user?.id
    await expenseStore.addExpense(form)
    router.push('/app/expenses')
  } catch (err) {
    console.error('Error saving expense:', err)
  }
}

function goToAddCategory() {
  noCategoryDialog.value = false
  router.push('/app/categories/add')
}
</script>
